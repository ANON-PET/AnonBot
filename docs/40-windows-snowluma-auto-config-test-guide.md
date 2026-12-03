# Windows 测试指导：SnowLuma 自动配置与 QQ 私聊

适用版本：本项目当前源码、Windows 11 x64、SnowLuma 2.4.0。先按 [Windows 启动指南](38-windows-dsh-run-guide.md) 启动 PostgreSQL、后端和前端。本指导的重点是验证“创建部署 → 自动写入 OneBot 配置 → SnowLuma 连接 → QQ 私聊回复”。

## 测试边界

- 使用专用测试 QQ，且由你本人完成 SnowLuma WebUI 登录、QQ 登录及 hook。再准备另一个 QQ 账号发送测试私聊。
- 测试会创建普通 Bot、部署和聊天记录。不要删除、重置已有数据库，也不要在使用中的正式 QQ 或正式 SnowLuma 配置上试验令牌轮换。
- 不把数据库密码、DeepSeek Key、WebUI 密码、OneBot token、QQ Cookie、二维码、完整私聊内容或包含它们的配置文件发给 AI 或放进报告。需要截图时遮住 QQ 号及令牌；报告只写脱敏结论。
- 每项只记 `预期 / 实际观察 / PASS、FAIL、BLOCKED、NOT RUN`。编译通过、配置写入、WebSocket 连接和真实 QQ 回复是四个不同结果。

## 1. 准备与静态检查

在同时包含 `build.sbt`、`frontend/package.json`、`Start-AnonBot.cmd` 的项目根目录运行：

```powershell
node .\scripts\verify-static.mjs
```

预期：56 对前后端公开 API 一一对应、19 个表初始化器、Scala 25 项测试通过、TypeScript 检查和前端构建通过。任何一项失败，记录失败项和脱敏错误，不进入真实 QQ 测试。

检查 SnowLuma 安装目录内存在 `release.json`、`index.mjs`、`node.exe`。后端必须以本机地址 `127.0.0.1` 运行，启动时的 `QQBOT_SNOWLUMA_HOME` 必须指向这个安装目录。启动后访问 `http://127.0.0.1:8080/health`，预期返回 `{"status":"ok"}`。

## 2. 自动写入配置

1. 确认 SnowLuma 已停止，5099 端口没有其他服务监听。进入 AnonBot 的 Bot 部署页，创建 `SnowLuma · OneBot v11` 部署，填写**测试 Bot 登录的 QQ 号**和**允许执行命令的操作 QQ 号**。
2. 预期页面显示“部署已创建，SnowLuma 配置已自动写入”。若显示“尚未写入”，保留页面上的一次性配置，按错误提示处理并点击“重试写入”；不要先刷新页面或启动 SnowLuma。
3. 在 Windows 本机检查 `SnowLuma安装目录\config\onebot_<测试Bot QQ号>.json`。只检查名为 `anon-bot-platform` 的 `networks.wsClients` 条目是否恰好一个，`url` 是否为 `ws://127.0.0.1:8080/connectors/onebot/v11/ws`，`role` 是否为 `Universal`，`messageFormat` 是否为 `array`，`reportSelfMessage` 是否为 `false`，以及 `accessToken` 是否**非空**。不要打印令牌本身。

可以在 PowerShell 本机进行不回显令牌的检查：

```powershell
$snowHome = Read-Host 'SnowLuma 解压目录'
$testUin = Read-Host '测试 Bot QQ 号'
$configPath = Join-Path $snowHome ("config\onebot_{0}.json" -f $testUin)
$config = Get-Content -LiteralPath $configPath -Raw | ConvertFrom-Json
$clients = @($config.networks.wsClients | Where-Object { $_.name -eq 'anon-bot-platform' })
"AnonBot连接数: $($clients.Count)"
if ($clients.Count -eq 1) {
  [pscustomobject]@{
    Url = $clients[0].url
    Role = $clients[0].role
    MessageFormat = $clients[0].messageFormat
    ReportSelfMessage = $clients[0].reportSelfMessage
    HasToken = -not [string]::IsNullOrWhiteSpace($clients[0].accessToken)
  }
}
```

上述检查**不要**用 `Get-Content` 单独打印整份配置，也不要把 `$config` 或 `$clients` 直接输出到聊天或报告。

## 3. 保留现有设置与运行中保护

- **已有账号配置时**：先在本机确认原有非 AnonBot 的设置和连接；重新生成 OneBot 配置后，再确认它们仍在、`anon-bot-platform` 仍只有一个，并出现 `onebot_<QQ号>.json.bak.*` 备份。备份含旧令牌，只留在本机。若测试账号没有其他连接，就记录“保留其他连接：NOT RUN”，不要为了测试而改写真实配置。
- **运行中轮换时**：只在专用测试 Bot 上操作。SnowLuma 正运行时点击“重新生成连接配置”，预期页面提示先停止并显示“重试写入”，不能声称已写入。此操作会立即使旧令牌失效。停止 SnowLuma 后点“重试写入”，确认成功，再重新启动。
- 如果页面刷新后一次性令牌已消失，使用“重新生成连接配置”取得新令牌；不要尝试从数据库或备份中恢复旧令牌。

## 4. SnowLuma 与 QQ 私聊闭环

1. 配置写入成功后，在部署页启动 SnowLuma，打开本机 WebUI。由你本人完成 WebUI 验证、测试 QQ 登录及 hook。平台不应索取或显示这些凭证。
2. 刷新部署页。`pending` 变成 `running` 仅表示反向 WebSocket 已认证；若仍为 `pending`，检查 SnowLuma 的连接状态和脱敏错误，不要立刻判定 QQ 消息功能失败。
3. 用**另一个测试 QQ**向 Bot 发一条无隐私、便于辨认的私聊。预期后端收到一条私聊事件，保存用户消息，调用已配置的聊天模型，保存 Bot 回复，并在对方 QQ 收到**一条**回复。
4. 如未配置聊天模型 Key，模型应明确报不可用；不得把默认文字当成真实模型回复。若失败或超时，先检查会话和 QQ 是否已有回复，避免重复发送测试消息。
5. 群聊在当前版本应被识别后忽略，不进入保存和模型调用；本次指导不要求向真实群发送测试消息。

## 5. 结果记录模板

| 检查项 | 预期 | 实际观察 | 状态 |
| --- | --- | --- | --- |
| 静态检查 | 56 对 API、25 项测试、前端构建通过 |  | PASS / FAIL / BLOCKED / NOT RUN |
| 自动写入 | 页面成功，账号文件存在且 AnonBot 连接恰好一个 |  |  |
| 现有配置保留 | 其他设置未丢失，备份存在 |  |  |
| 运行中保护 | 拒绝写入，停止后可重试 |  |  |
| WebSocket | 部署状态为 `running` |  |  |
| 真实 QQ 私聊 | 对方收到一条实际回复，前后消息已保存 |  |  |

最后只报告**达到的最高验证级别**：`代码已验证`、`配置写入已验证`、`连接已验证` 或 `QQ 私聊闭环已验证`。没有观察到真实回复时，不写“QQ Bot 已可用”。测试结束时在部署页停止由平台启动的 SnowLuma，再分别关闭前后端终端；不要强制结束其他 QQ、Node 或 Java 进程。
