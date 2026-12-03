# SnowLuma 2.4.0 自动写入 OneBot 配置

2026-11-08。依据用户提供的 SnowLuma 2.4.0 Windows x64 发布包 `index.mjs` 核对配置路径与接口；本功能尚未在 Windows 真机验证。

## 发布包中的实际契约

- SnowLuma 从工作目录下的 `config/onebot.json` 读取全局设置，从 `config/onebot_<QQ号>.json` 读取账号设置。平台启动 SnowLuma 时将工作目录设为 `QQBOT_SNOWLUMA_HOME`。
- 反向 WebSocket 客户端位于 `networks.wsClients`；本项目使用 `name: anon-bot-platform`、`role: Universal`、`messageFormat: array`、`reportSelfMessage: false`、`reconnectIntervalMs: 5000` 和本机后端 WebSocket 地址。
- WebUI 有 `GET /api/config/:uin` 与 `POST /api/config/:uin`；请求使用 WebUI 会话令牌（`X-SnowLuma-Token` 或 Bearer）。POST 会验证并保存完整配置，运行中的应用还要处理即时生效结果。平台目前不持有 WebUI 密码或会话令牌，因此选用 SnowLuma 停止时写文件的方式。

## 平台行为

创建 OneBot 部署或重生成令牌后，前端立即调用已登录且校验部署所有权的 `ApplySnowLumaConfigMessage`。后端再次确认一次性令牌与数据库中当前哈希对应，并只在本机 Windows、SnowLuma 2.4.0 `win32-x64`、后端监听本机且 SnowLuma 停止时写文件。已有账号配置先备份，再只替换名为 `anon-bot-platform` 的连接；其他连接和配置字段保留。写入时使用临时文件和原子替换。令牌不会被保存到平台数据库明文，也不会进入源码。

如果自动写入失败，部署仍已创建或令牌仍已轮换；页面保留这一次的令牌并显示“重试写入”。不要在写入失败后直接启动 SnowLuma。刷新页面后一次性令牌不再可见，需重新生成连接配置。备份文件可能包含旧连接令牌，仍属于秘密文件，只能留在本机 SnowLuma 配置目录。

## Windows 验收

逐项操作与结果记录见 [Windows 自动配置测试指导](40-windows-snowluma-auto-config-test-guide.md)。

1. 使用专用测试 QQ，保持 SnowLuma 停止；创建部署，检查页面出现“已写入”。本机只检查配置中的字段名称和值类型，不截图或复制真实 token。
2. 在原有账号配置中先放一个非 AnonBot 的测试连接，再重新生成部署令牌；确认该连接保留、AnonBot 连接只有一个、备份存在。
3. SnowLuma 运行时尝试轮换：应显示需要先停止并允许重试；停止后点击重试，才重新启动。
4. 登录 QQ、完成 hook 后，以第二个测试 QQ 发私聊，确认后端部署变为 `running` 且收到实际回复。配置写入成功本身不等于 QQ 接通。

QQ 登录、hook 和 WebUI 密码仍由用户在 SnowLuma 本机完成。平台未接管这些步骤，也未实测 SnowLuma 的热更新行为。
