# QQ 空间评论与平台公开提醒：实现和验收边界

更新日期：2026-11-07。本页接续 `34-user-experience-and-next-qq-capabilities.md`；第 34 页描述的是上一检查点，本页是当前实现。

## 需求与已实现流程

1. **QQ 空间**：`own_reply` 回复自己说说下的评论；`allowed_comment` 评论白名单 QQ 的说说；`allowed_reply` 回复白名单 QQ 说说下的评论。用户在发布台维护白名单，读取目标说说及第一页一级评论，保存正文和计划时间，逐条勾选并确认。后台到期前再次核对当前 SnowLuma QQ、用户绑定的 OneBot 部署、白名单、目标说说和父评论作者，再调用 `comment_qzone`。失败或结果不明不自动重试，避免重复发言。回复自己说说下的评论不需要把评论者加进白名单。
2. **B站／小黑盒**：每日关注依关键词和偏好词发现候选。只有可识别视频或帖子 ID 的候选才会自动生成公开 @ 草稿。用户保存自己的公开账号 ID 与显示名称，可编辑正文，再逐条确认。后台每 30 秒检查已确认草稿，使用 Bot 专属账号尝试发送；本地工具没有配置时草稿留在队列。发送器核对 Bot 登录身份并要求评论 ID 回执。小黑盒还要求读回验证成功；失败或结果不明不会自动重试。
3. **身份边界**：前端只传 token；后端路由转换为可信用户 ID。QQ 白名单、草稿、资料候选和平台资料均按可信用户归属查询。网页不保存 B站、小黑盒 Bot 凭证、SnowLuma token 或 DeepSeek Key。

## 本机配置步骤

- 在 Windows 启动项目时，`Start-AnonBot.cmd` 可在本次进程里隐藏输入数据库密码、DeepSeek Key 和 SnowLuma HTTP token。不要把真实值写入 `env.example.txt`、截图或作业包。
- QQ：在部署页为同一用户的 Bot 绑定 SnowLuma 当前登录的 QQ，再在启动脚本配置 SnowLuma 的本机 HTTP 根地址、当前 QQ 号及所需 token。到发布台逐条添加他人 QQ 白名单，选目标和时间。SnowLuma 的 `get_qzone_msg_list`、`get_qzone_msg_detail`、`comment_qzone` 在目标 Windows 11 / SnowLuma 2.4.0 上仍需实测。当前只读目标列表取前 20 条说说、详情取前 50 条一级评论；旧评论不在这一页时不会自动发送。
- B站：单独安装 [OpenCLI](https://github.com/jackwener/OpenCLI) 与其 Browser Bridge（`npm install -g @jackwener/opencli`），先在本机验证其已连接你登录 Bot 账号的浏览器。OpenCLI 目前要求 Node.js 21+；本项目自身允许较低版本，因此使用 B站评论时以 OpenCLI 要求为准。官方项目文档以 Chrome 为主要示例；你计划用 Edge，因此要先在 Edge 手动验证扩展和 `opencli bilibili me -f json`。记录 Bot 账号的公开数字 UID，在启动脚本选择启用 B站评论并填写 UID。Windows 启动脚本会定位已安装包的 JavaScript 入口，后端经 `node` 直接运行，避免评论正文经过 `cmd.exe`。发送器会校验当前账号 UID，再搜索被 @ 名称，要求搜索首位用户的公开 UID 和名称与平台内保存的资料一致；不一致则拒绝发出。不要把浏览器 Cookie 交给本项目。OpenCLI 的评论命令要求 `--execute`，源码会尝试把 `@名称` 转成真实提及；含空格名称暂不自动发送。必须用被 @ 账号检查通知。
- 小黑盒：单独安装 [xiaoheihe-cli](https://github.com/AaronZ345/xiaoheihe-cli)（MIT；需要 Python 3.11+ 与 uv，可执行 `uv tool install git+https://github.com/AaronZ345/xiaoheihe-cli.git`），在 Windows 执行 `xiaoheihe-cli login --browser edge`，由你在弹出的**独立 Edge 网页窗口**完成 Bot 账号登录。它不接管你已打开的普通 Edge 标签页；会把通过验证的会话保存在你本机的应用目录。先执行 `xiaoheihe-cli auth status` 确认账号，再在启动脚本填写 Bot 的公开数字 ID。后端只调用本机 CLI 的 `auth status` 和 `comment create`，不读取会话文件，也不需要额外启动无鉴权的本地 HTTP 服务。只有 `accepted=true`、`verified=true` 且有评论 ID 才记为已发出；`@名称` 是否触发站内通知仍须用被 @ 账号实测。该工具的源码和二进制没有并入课程项目。
- 在资料侦察站填写你自己的 B站与小黑盒**公开**账号 ID、显示名称。用户说“稍后提供”，所以目前没有可进行真实 @ 验证的账号资料。无需向 AI 提供密码、Cookie 或 token。

## 状态解释

- `draft`：仅保存，尚未获准对外发送。
- `approved`：用户逐条确认，等待后端运行及插件就绪；不代表已经发送。
- `sending`：已领取任务；若进程中断，下一轮标记为失败，不自动重试。
- `published`：SnowLuma 或本地平台工具返回成功及需要的远端 ID（QQ 旧接口可能没有评论 ID）；小黑盒还要求工具读回验证。这不能单独证明 @ 通知送达或长期稳定。
- `failed`：发送结果不明确、目标或账号不符。先人工核对原帖；删除后可重新建稿。系统不自动重复发送。

## 代码评审入口

后端从 `microservices/publishing/objects/QzoneCommentKind.scala`、`tables/QzoneCommentTable/`、`api/PublishDueQzoneCommentsMessage.scala` 与 `infrastructure/publishing/SnowLumaQzoneClient.scala` 开始。B站／小黑盒从 `microservices/research/objects/ResearchMentionDraft.scala`、`tables/ResearchMentionDraftTable/`、`api/PublishApprovedResearchMentionsMessage.scala` 和 `infrastructure/research/ResearchMentionPublisher.scala` 开始。前端在 `frontend/src/pages/publishing/components/QzoneCommentPanel.tsx`、`frontend/src/pages/research/components/ResearchMentionPanel.tsx`；公开 API class 分别位于 `frontend/src/apis/publishing/`、`frontend/src/apis/research/`。

这是按课程 `Message.plan(connection)`、Table/Initializer、Routes 和强类型 ID/enum 组织的实现。公开 API 名称应与前端 class 相同。当前有 50 对公开 API、18 张表；新增表用于白名单、评论草稿、平台被 @ 资料和平台评论草稿。

## 验收仍需的两项

1. Windows 11 / SnowLuma 2.4.0 以独立测试 QQ 账号验证读取说说、读取评论、回复自己说说评论、对白名单他人说说评论和定时发送。不能用编译成功代替这些结果。
2. 你在 Edge 网页分别登录两个 Bot 专属账号后，先分别发送一条已确认测试评论，并用你自己的账号核对 B站与小黑盒是否真的收到 @ 通知。特别是小黑盒：当前只具备审核后发表评论的接口，真实 @ 机制尚未确认。
