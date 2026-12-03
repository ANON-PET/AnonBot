# Windows 11 本地启动

在项目根目录双击 `Start-AnonBot.cmd`。脚本检查 JDK、sbt、Node/npm、PostgreSQL 和端口，再分别打开后端与前端窗口。数据库密码在本机隐藏输入，只传给本次后端进程；脚本不会保存密码或修改系统设置。

首次使用时，请先安装 JDK 21、sbt 1.x、Node.js 20.19+ 或 22.12+、PostgreSQL。PostgreSQL 官方安装入口为 <https://www.postgresql.org/download/windows/>。在 pgAdmin 中创建可登录的 `qqbot` 角色并设置密码，再创建所有者为 `qqbot` 的 `qqbot` 数据库。其密码在启动时输入；后端首次连接时会初始化项目表。若你已经使用不同的数据库地址或用户名，请先在运行脚本的 PowerShell 会话设置 `QQBOT_DB_URL`、`QQBOT_DB_USER`；本机端口探测可用 `QQBOT_DB_HOST` 和 `QQBOT_DB_PORT` 调整。不要把真实密码写入源码或提交包。

启动时可选择隐藏输入 DeepSeek Key（作为回退）、自定义 RSSHub 根地址以及 SnowLuma 本机 HTTP 发布地址和目标 QQ。启动后访问 <http://127.0.0.1:5173/welcome>。登录后可在“连接与设置”保存并测试两套 DeepSeek Key；平台保存的 Key 优先于启动环境，新请求立即生效。状态页的“已配置”只表示存在 Key，不等于测试连接已通过。

双击 `Start-AnonBot.cmd` 后，脚本询问是否临时输入两套 DeepSeek Key；可以直接跳过，在网页“连接与设置”分别保存 Bot 聊天 Key 与平台辅助 Key（人设草案、资料摘要、QQ 空间文案）。网页保存的内容按当前平台用户入库，本机 `~/.anonbot/model-key-master.bin` 用于加密；迁移电脑或重装系统时需保留此文件，否则须重新填写 Key。环境变量 `QQBOT_CHAT_DEEPSEEK_API_KEY` 和 `QQBOT_ASSISTANT_DEEPSEEK_API_KEY` 仅在网页没有对应配置时使用；旧 `QQBOT_DEEPSEEK_API_KEY` 仍作为聊天 Key 回退。不要把真实 Key 写到源码、提交文件或命令记录中。SnowLuma 安装、QQ 扫码和真实私聊测试仍由用户在 Windows 上完成。
