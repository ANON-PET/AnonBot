# 交给 dsh 的 Windows 11 启动指南

平台 Key 与空间文案的新验收步骤见 [41 号指导](41-windows-model-key-and-qzone-draft-test.md)。

适用：当前 `qq-bot-digital-member-class-design` 源码，Windows 11 x64，SnowLuma 2.4.0。先确认 Windows 上是**包含本指南及 `Start-AnonBot.cmd` 的最新源码**；旧的作业打包副本可能没有平台内 SnowLuma 启动功能。

## 给 dsh 的任务边界

请定位项目根目录（同时有 `build.sbt`、`frontend/package.json`、`Start-AnonBot.cmd`），阅读 `AGENTS.md`（若有）、本指南和 `docs/37-snowluma-local-process-checkpoint.md`。先做只读环境检查，再启动 PostgreSQL、后端和前端，观察健康状态；我本人输入数据库密码、两个 DeepSeek Key、SnowLuma WebUI 密码，完成 QQ 登录/hook 和一次性 OneBot token 粘贴。不要向聊天索取、回显、保存或截图这些秘密。不要删除数据库、杀死不明进程、轮换旧部署 token、发送真实 QQ 消息或公开帖子。遇到需要我操作的步骤，说明具体页面和按钮并等待。

## 1. 启动前检查

在项目根目录打开 PowerShell，确认以下文件和版本：

```powershell
Test-Path .\build.sbt
Test-Path .\frontend\package.json
Test-Path .\Start-AnonBot.cmd
java -version
sbt --version
node --version
npm --version
```

前三项应为 `True`。项目采用 JDK 21、sbt 1.x、Node 22.12+ 和 PostgreSQL。检查 PostgreSQL 是否在 `127.0.0.1:5432` 监听，并确认 8080、5173 是否已被本项目占用；若已有实例，先识别进程，不要直接结束。SnowLuma 目录应在当前 Windows 用户的 `Documents\deepseek-harness\default-workspace\_incoming\SnowLuma-v2`，其中应有 `release.json`、`index.mjs` 和 `node.exe`。无需把第三方二进制复制进项目。

如需完整静态检查，在项目根目录运行：

```powershell
node .\scripts\verify-static.mjs
```

当前源码预期检查 56 对公开 API、19 个表初始化器、Scala 25 项测试、TypeScript 类型检查和前端构建。若 `node_modules` 缺失，项目启动脚本会执行 `npm ci`。若 dsh 的沙箱对 Vite 子进程报 `EPERM`，先确认权限边界，再用允许的终端单独运行 `npm run build`；不要把 `EPERM` 直接归咎于源码。

## 2. 数据库与前后端

优先使用已经为此项目准备的数据库。若没有数据库或账号，先报告缺项，由我决定是否创建；绝不删除或重置现有库。测试功能时优先使用独立测试库。若数据库 URL/用户名不是默认值，在**启动脚本所在的 PowerShell 窗口**先设置非秘密变量：

```powershell
$env:QQBOT_DB_URL = 'jdbc:postgresql://127.0.0.1:5432/qqbot_integration_test'
$env:QQBOT_DB_USER = 'qqbot_test_runner'
& .\Start-AnonBot.cmd
```

上面的库名和用户名是示例，只有确认实际测试库存在时才使用。默认启动会连接 `qqbot` 数据库和 `qqbot` 用户。脚本会探测 SnowLuma 安装目录，并打开两个独立 PowerShell 窗口运行后端和前端。我本人在隐藏输入提示中填写数据库密码。两套 DeepSeek Key 可以跳过启动时输入，登录网页后在“连接与设置”保存和测试；平台保存的 Key 优先于环境变量，新请求立即生效。Key 不写入源码。

等待后端显示就绪，检查 `http://127.0.0.1:8080/health` 返回 `{"status":"ok"}`；再打开 `http://127.0.0.1:5173/welcome`。如果前端提示 `vite: command not found`，在 `frontend` 有 `package-lock.json` 的前提下运行 `npm ci`，随后 `npm run dev`。只在识别旧实例后处理端口冲突。

## 3. 在平台中启动 SnowLuma

登录 AnonBot → 选择 Bot → 部署页 → 保持 SnowLuma 停止，创建 `SnowLuma · OneBot v11` 部署。页面应显示配置已自动写入对应 QQ 号的 `config/onebot_<QQ号>.json`。如果没有写入，先按页面提示处理并点击“重试写入”；不要把令牌发给 dsh。然后点击“启动 SnowLuma”，刷新状态并观察**平台管理的进程**及本机 5099 端口。若 5099 已有外部服务，平台不会接管或停止它。按钮只能停止当前后端、当前创建者启动的进程。

点击“打开本机 SnowLuma WebUI”。我本人输入 WebUI 密码、登录 QQ、完成 hook。正常情况下反向 WebSocket 客户端已由平台写入，无需手动粘贴令牌。连接地址通常是 `ws://127.0.0.1:8080/connectors/onebot/v11/ws`。令牌不要发给 dsh 或放入报告。回平台刷新，部署状态变为 `running` 仅表示 WebSocket 已认证；仍需由我用第二个测试 QQ 私聊，才能验证完整回复链路。

若平台显示 5099 有监听但 OneBot 仍为 `pending`，依次由我核对 WebUI、QQ hook、反向 WS 配置与令牌。平台目前**不能读取 hook 状态**；自动写入 OneBot 配置也尚未经过 Windows 实机验证。不要把“端口可达”写成“QQ 已接通”。

## 4. 结束与结果记录

每步记录 `预期 / 实际观察 / PASS、FAIL、BLOCKED 或 NOT RUN`，只保留脱敏证据。先在部署页停止**由平台启动**的 SnowLuma，再在两个服务窗口分别按 `Ctrl+C` 停止前后端；不要强制结束 QQ、PostgreSQL 或其他 Node/Java 进程。若后端已重启，平台不能再认领旧进程，需在 SnowLuma 本机退出。

静态检查通过、端口有监听和 OneBot `running` 是三个不同结论。只有真实私聊进入后端、保存生成与回复、并在测试 QQ 收到一条回复，才能报告“QQ 私聊闭环通过”。本指南只要求启动与核对；公开评论和 QQ 空间发布需另行逐条确认，不作为启动测试的一部分。
