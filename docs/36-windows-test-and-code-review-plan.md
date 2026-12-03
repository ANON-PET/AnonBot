# Windows 测试与 Code Review 阅读方案

更新日期：2026-11-08。适用于本文件夹当前源码；较早的 `qqbot-windows-integration-test` skill 和 `docs/16-code-review-reading-guide.md` 含历史数字及“评论尚未实现”的旧描述，测试时以本页、当前源码和实际观察为准。

## 一、先准备什么

- Windows 11 x64、一份完整源码、JDK 21、sbt 1.x、Node.js 22.12+、PostgreSQL。B站 OpenCLI 目前要求 Node.js 21+；使用 Node 22 可同时满足前端与 OpenCLI。小黑盒发送另需 Python 3.11+、uv 和 `xiaoheihe-cli`。
- 用**独立测试数据库**，例如 `qqbot_integration_test`，不要复用已有个人数据。先在 pgAdmin 建立专用角色和数据库，后端首次启动会初始化表；不删除、重置已有数据库。
- 准备一个 Bot 测试 QQ 和一个私聊发送者 QQ。测试 QQ 空间评论还需你可控制的目标说说及评论。B站与小黑盒分别准备 Bot 专属账号和被 @ 的测试账号。账号登录、扫码、密钥输入由你在 Windows 本机完成，不发到聊天里。
- 建议记录一张表：`测试项 | 预期 | 实际观察 | PASS/FAIL/BLOCKED/NOT RUN | 脱敏证据`。编译通过只记为“代码验证”，不能记成“真实平台已接通”。

## 二、Windows 测试顺序

### 1. 静态检查：先确认能交作业

在项目根目录的 PowerShell 中核对 `build.sbt`、`frontend/package.json`、`backend/src/main/scala` 都存在，再运行：

```powershell
java -version
sbt --version
node --version
npm --version
psql --version
node .\scripts\verify-static.mjs
```

静态脚本检查前后端公开 Message 名称、表初始化器数量、源码中疑似密钥、Scala 测试、TypeScript 类型检查与 Vite 构建。当前源码预期为 **56 对公开 API、19 张表**；Mac 上最近一次静态检查为 **Scala 25 个测试通过**。Windows 要重新运行，不能沿用 Mac 结果。若前端依赖缺失，在 `frontend` 有 `package-lock.json` 时先执行一次 `npm ci`，再重跑静态脚本。

### 2. 本地应用：数据库、账号、Bot、沙盒

在专用测试库已经建立后，从项目根目录的 PowerShell 设置**非密钥**配置，再运行启动脚本：

```powershell
$env:QQBOT_DB_URL = 'jdbc:postgresql://127.0.0.1:5432/qqbot_integration_test'
$env:QQBOT_DB_USER = 'qqbot_test_runner'
.\Start-AnonBot.cmd
```

脚本会询问数据库密码，并在两个可见终端启动后端与前端。若实际测试角色或数据库名称不同，替换上面的示例名称。先访问 `http://127.0.0.1:8080/health`，确认 `status=ok`；再打开 `http://127.0.0.1:5173/welcome`。

在网页依次做：注册测试用户 → 选模板 → 创建 Bot → 编辑人设 → 加技能 → Web 沙盒发一条无隐私内容 → 查看历史、状态和记忆。先不配 DeepSeek Key，验证模型失败被明确保存、没有伪造回答；再到“连接与设置”分别保存和测试两套 Key，无需重启后端，验证一条用户消息对应一次生成和一条回答。Ollama 是可选的上下文整理器，不能代替 DeepSeek 成为默认回答模型。重启后检查 Bot 和消息仍在，确认数据来自数据库。

在无 SnowLuma 配置时，QQ 空间草稿应停留在 `draft`；未逐条确认的评论草稿也不能发出。对不存在的 Bot ID、无效输入、其他用户的 Bot 各试一次，检查页面给出错误且没有修改不属于当前用户的数据。

### 3. 资料发现：分别验证两个来源

在 `/research` 建立 B站和小黑盒每日关注，填关键词与偏好描述，观察候选链接与相关性排序。打开原帖核对标题和内容。**B站是公开视频搜索源；小黑盒当前主要取公开资讯流，不是全站刷帖。**RSSHub 不可达应记 `BLOCKED` 或明确失败，不应把空结果冒充“没有相关内容”。

先只保存被 @ 账号的公开 ID 和名称，检查候选可生成草稿、编辑、删除；**不要为检查页面而确认真实公开评论**。没有本地发送器配置时，即使草稿获准，也应停在等待状态。

### 4. QQ 私聊：SnowLuma 真机闭环

先保持 SnowLuma 停止，再在 Bot 部署页创建 SnowLuma OneBot v11 部署。检查页面是否显示“已写入”，并在本机确认 `config/onebot_<测试QQ号>.json` 中有且只有一个名为 `anon-bot-platform` 的反向 WebSocket 客户端；不要截图或复制其中令牌。核对 URL 为 `ws://127.0.0.1:8080/connectors/onebot/v11/ws`，已有其他连接和设置没有被覆盖。若写入失败，保留脱敏错误，停止 SnowLuma 后重试。QQ 登录和 hook 仍由你本人在 Windows 完成。

连接页应从 `pending` 变为 `running`。用**另一个测试 QQ** 发一条独特且无隐私内容的私聊，逐项确认：SnowLuma 收到私聊事件 → 后端接受 → 数据库保存用户消息和生成状态 → DeepSeek 返回 → 数据库保存 Bot 回复 → 对方 QQ 收到一条回复。断开并重连后检查状态变化；群聊 v1 应在入库和模型调用之前被忽略。任何一环未观察到，都不要写“QQ 闭环成功”。

### 5. QQ 空间：先草稿，后少量真实发送

先在 `/publishing` 选择已完成人设的 Bot，输入主题生成一版可编辑说说；确认生成不会自动保存。再检查草稿、可见范围、计划时间和逐条确认。真实发说说时使用测试 QQ、`only_me` 可见范围与无隐私正文；确认前记录目标、正文、可见范围和时间，确认后检查到期才发送、SnowLuma 返回成功以及测试 QQ 空间实际可见。

评论分三种独立测试：回复自己说说下的评论；评论白名单 QQ 的说说；回复白名单 QQ 说说下的评论。再做反例：非白名单 QQ 不能作为他人说说目标；白名单移除后，尚未发送的评论不能继续发送。每条评论都由你核对目标、正文和时间后逐条批准。失败或结果不明时先看原帖，不能立即重试，以免重复评论。SnowLuma 2.4.0 的实际评论接口仍须在 Windows 验证。

### 6. B站／小黑盒：最后测试公开评论与 @

先在 Edge 网页用各自的 Bot 专属账号登录。B站安装 OpenCLI 与浏览器扩展后，执行 `opencli bilibili me -f json`，确认返回的是 Bot UID。小黑盒另装 `xiaoheihe-cli`，执行 `xiaoheihe-cli login --browser edge`，在弹出的**独立 Edge 网页窗口**由你登录，再执行 `xiaoheihe-cli auth status` 核对 Bot 账号。后端启动脚本只填写公开 Bot ID 和本机工具路径，不接收账号密码或 Cookie。

在资料侦察站用一条无隐私候选建评论草稿，核对原帖、被 @ 账号的公开 ID/名称和正文，再逐条确认。分别检查：本地工具账号匹配、评论有远端 ID、原帖能看到评论、被 @ 的账号是否真的收到站内通知。**发表评论成功不等于 @ 通知成功**；B站和小黑盒分别记录结论。若小黑盒返回 `accepted=true` 但 `verified=false`，按结果不明处理，不自动再发一次。

### 7. 结束与记录

通过 `Ctrl+C` 停止前后端与本地工具，关闭对应终端。记录每一阶段的预期和实测状态；将密码、Key、连接 token、Cookie、二维码、私人聊天全文从截图和报告中去掉。提交包再检查一次：包含前后端完整源码及资源，排除 `node_modules`、`target`、编辑器缓存、登录会话和外部 SnowLuma/平台工具。

## 三、Code Review 阅读路线

目标是理解一条请求怎样从前端走到数据库，再返回页面；不用按目录逐个读完 50 个 API。

### 第一轮：强类型与主链路，约 40 分钟

1. **类型，10 分钟**：按 `BotId.scala` → `BotName.scala` → `BotStatus.scala` → `BotPersona.scala` → `BotProfile.scala` 阅读，目录在 `backend/src/main/scala/qqbot/microservices/bots/objects/`。逐个回答：它代表什么业务含义？为什么不直接用 `Long` 或 `String`？非法值在哪个 `from...` 被拒绝？`Option` 和 enum 防止了什么歧义？
2. **后端操作，15 分钟**：读 `bots/objects/apiTypes/UpdateBotPersonaRequest.scala` → `bots/routes/BotsRoutes.scala` → `bots/api/UpdateBotPersonaMessage.scala` → `bots/tables/BotProfileTable/BotProfileTable.scala` 及同目录 Initializer。看前端能传什么、token 在哪里转为可信 `UserId`、`plan(connection)` 先检查什么、SQL 和行映射藏在哪里、表列与约束是否支持这些类型。
3. **前端同一操作，15 分钟**：读 `frontend/src/apis/shared/APIMessage.ts` 与 `sendAPI.ts` → `frontend/src/apis/bots/UpdateBotPersonaMessage.ts`、`objects.ts` → `frontend/src/pages/personaStudio/hooks/usePersonaStudioPage.ts` → `components/PersonaForm.tsx` → `index.tsx`。看构造参数和返回字段是否与后端一致；哪些是表单核心状态，哪些由纯函数计算；loading/error 是否可见。

用一行文字记录这条链路：**表单 → 前端 Message.send() → HTTP/JSON → BotsRoutes → UpdateBotPersonaMessage.plan() → BotProfileTable → 响应 → 页面状态更新**。

### 第二轮：新功能重点抽查，约 40 分钟

1. **QQ 空间，20 分钟**：读 `publishing/objects/QzoneCommentKind.scala`、`QzoneCommentDraft.scala`、`QzoneCommentStatus.scala` → `publishing/api/ApproveQzoneCommentMessage.scala`、`PublishDueQzoneCommentsMessage.scala` → `publishing/tables/QzoneCommentTable/` → `infrastructure/publishing/SnowLumaQzoneClient.scala` → 前端 `pages/publishing/components/QzoneCommentPanel.tsx`。重点问：白名单只限制他人说说吗？旧草稿在白名单删除后能否发？定时和确认是否缺一不可？发送失败为何不能自动重试？
2. **公开 @，20 分钟**：读 `research/objects/ResearchMentionDraft.scala`、`ResearchMentionStatus.scala` → `research/api/ApproveResearchMentionDraftMessage.scala`、`PublishApprovedResearchMentionsMessage.scala` → `research/tables/ResearchMentionDraftTable/` → `infrastructure/research/ResearchMentionPublisher.scala` → 前端 `pages/research/components/ResearchMentionPanel.tsx`。重点问：候选与草稿是否归属当前用户？Bot 登录 ID 与被 @ 的用户 ID 是否分开？公开评论是否必须先人工确认？评论回执和真正的 @ 通知是否被混为一谈？

### 每看一个文件，只记五项

| 项目 | 要回答的问题 |
| --- | --- |
| 职责 | 这个文件只管哪一步？有没有把 SQL、权限、UI 混在一起？ |
| 输入类型 | `BotId`、`UserId`、状态 enum 等是否表达了真实含义？外部原始字符串在哪里转换？ |
| 输出与错误 | 返回 `Option`、`Either`、`IO` 还是前端状态？缺失和失败会不会被误报成功？ |
| 权限与副作用 | 谁验证 token、归属和白名单？哪个边界执行数据库/网络写入？ |
| 对齐 | 前端字段、JSON、后端 Message、表列及状态名称是否一致？ |

评审记录可写成：`文件/函数 → 期望的不变量 → 实际证据 → 疑问或修改建议`。先标出不确定处，再用 Windows 测试确认；不要因为编译通过就认为外部平台链路已成功。
