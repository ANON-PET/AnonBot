# SnowLuma 本机进程管理检查点

此文记录当时的进程管理状态；后续 OneBot 自动配置实现见 `docs/39-snowluma-onebot-auto-config.md`。

2026-11-08。依据用户提供的 Windows 安装目录和 SnowLuma 2.4.0 发布包。此处只管理本机进程；QQ 登录、hook、WebUI 密码和 OneBot 配置仍由用户在 SnowLuma 中完成。

## 已实现

- `Start-AnonBot.cmd` 启动时在当前 Windows 用户的 `Documents/deepseek-harness/default-workspace/_incoming/SnowLuma-v2` 探测安装目录；找不到时询问解压目录。路径通过 `QQBOT_SNOWLUMA_HOME` 传给后端，不写入源码或数据库。
- 后端默认只监听 `127.0.0.1`。进程操作还会检查 Windows、本机监听设置、`release.json` 的版本 `2.4.0` 和目标 `win32-x64`，以及 `node.exe`、`index.mjs` 是否存在。启动采用固定目录和参数，不执行网页传来的路径或命令。
- 部署页有启动、停止、刷新按钮。停止仅作用于当前后端、当前创建者启动的进程；已有外部服务占用 WebUI 端口时不会接管。端口、进程和 OneBot 连接分别展示。
- 对外启动和停止 API 都需用户登录；公开 API 总数现为 52 对。没有读取、保存或显示 SnowLuma 密码、QQ 登录材料和连接令牌。

## 边界与 Windows 验收

Mac 上只完成 Scala 编译、20 项已有测试、TypeScript 检查和前端构建；**未执行 Windows 进程启动**。在 Windows 上请依次确认：启动按钮使平台管理状态变为运行、5099 端口可达、WebUI 可打开；停止按钮只停止本次平台启动的 SnowLuma，不关闭 QQ 或其他程序；已有独立 SnowLuma 运行时按钮不会接管它；另一平台用户不能停止当前创建者启动的进程。

端口有监听不能证明服务身份，也不能证明 QQ 已 hook。OneBot `running` 只表示反向 WebSocket 已认证。完整私聊仍需按 `docs/36-windows-test-and-code-review-plan.md` 实测。后端重启后不能再管理此前由它启动但仍存活的进程；需在 SnowLuma 本机退出。QQ hook 状态、自动写 OneBot 配置、WebUI 密码管理及无需第二个网页的全流程尚未实现，不能声称原问题已完全解决。
