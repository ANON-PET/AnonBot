# QQ 群数字成员工坊：Scala 后端与 React 前端

> AnonBot 课程项目。项目自有代码和文档采用 [MIT License](LICENSE)；美术、视频、字体及外部运行时须分别遵守 [第三方说明](THIRD_PARTY_NOTICE.md)。根目录 MIT 许可不覆盖第三方资源。

## 仓库包含什么

本仓库保存 Scala 后端、React 前端、测试、启动脚本、项目文档与可随项目分发的前端资源。`frontend/node_modules/`、`frontend/dist/`、`target/`、本地数据库、真实密钥和登录资料不是源代码，按 `.gitignore` 排除。

SnowLuma 是独立的 Windows 运行时：仓库包含对接代码和 [配置说明](docs/39-snowluma-onebot-auto-config.md)，但**不包含 SnowLuma 压缩包、`node.exe` 或原生 `.node`/`.dll` 文件**。其发行包 EULA 限制把专有组件并入第三方仓库或安装包；请从 [官方 Releases](https://github.com/SnowLuma/SnowLuma/releases) 另行取得并在本机配置。没有 SnowLuma 时，项目的 QQ 相关真实发送能力不能据此视为已验证。

写代码时先看 [通用标准](CODE_STANDARD.md) 和 [类型定义指南](TYPE_DEFINITION_GUIDE.md)；Windows 启动步骤见 [运行指南](docs/38-windows-dsh-run-guide.md)。

本文件夹包含可编译的课程项目源码，以及按业务领域组织的前后端实现。运行状态与外部平台能力须按当前环境分别验证。

当前产物包括：

- 按 Scala 3 可编译结构编写的领域对象、值类型和枚举。
- API Message 与 API Response 类型。
- 服务归属、类关系和文件位置说明。
- 前端页面与后端 API 的对应关系。
- PostgreSQL Table、Initializer、约束和初始化顺序，包括会话、聊天消息、模型生成状态与 Bot 长期记忆表。
- 注册、密码登录、token 解析、模板列表、创建 Bot、修改人设、查看 Bot 详情、添加技能、启停技能、创建部署记录、读取会话消息和查看 Bot 统计。
- 服务级 Routes、全局路由与事务边界。
- 可运行的 http4s HTTP 入口、HikariCP 连接池和环境变量配置。
- React 19、TypeScript、Zustand 与 Vite 实现的前端，公开 API 类与后端路由一一对应。
- Web 沙盒非流式对话闭环：人设/技能/记忆 Prompt、最近 20 条上下文、DeepSeek 主回答、Ollama 本地整理、消息保存、幂等防重复、失败状态和最多三次重试。
- 最小记忆系统：12 条消息阈值摘要、Bot 级长期记忆、来源/范围/可见性、查看和删除。
- 工作台 Bot 删除与人设页 AI 草案生成。
- 欢迎页提供登录/注册双入口，并使用用户提供的 liquid UI 资源参数实现液体玻璃交互面板。
- 工作台 8 步创建路径与一个随页面提供边界提示的轻量工坊助手。
- 用户提供的 10 MB 视频皮肤已作为全界面循环背景，并配有可读性遮罩与减少动态效果支持。
- 只读资料侦察站：校验 B站、小黑盒与抖音链接；B站和小黑盒可尝试读取公开标题、简介和作者，抖音采用本机浏览器可见内容；随后生成摘要并保存、查看或删除资料卡。
- SnowLuma 部署可以绑定一个授权操作 QQ；该 QQ 可用 `/research` 私聊命令复用资料摘要与保存链路。
- 资料侦察站和 QQ `/search` 命令提供平台搜索交接：B站/抖音打开平台搜索页，小黑盒复制关键词后在客户端搜索。
- 资料侦察站和 QQ `/find` 命令可通过 RSSHub 的 B站公开搜索流、小黑盒公开游戏资讯流发现候选内容；关键词与偏好词只对标题和简介做初筛，结果由用户打开原文核对。
- QQ 空间发布台支持纯文字草稿、可见范围、计划时间和逐条审核。确认后的草稿由后台通过 SnowLuma 2.4.0 的 HTTP 动作尝试发布，校验登录 QQ、业务返回码和帖子 ID；真实发布须在 Windows 与目标账号实测。
- 工作台可切换 Bot，并依据人设、技能、沙盒会话和 QQ 部署记录显示创建进度；沙盒自动选择会话，无需手填数字 ID。
- 连接与设置页汇总数据库、模型、RSSHub、QQ 和 QQ 空间的配置或连接状态，并提供对应的下一步入口。
- 资料侦察站可为 B站和小黑盒建立每日关注，按必含关键词与偏好词匹配公开标题/简介，保存去重后的候选并按文本相关性排序。小黑盒来源仍是资讯流，不是全站帖子。现在可保存被 @ 账号、生成/编辑评论草稿、逐条审核，并通过 Edge 网页登录后的本机工具尝试发送；真实 @ 通知尚待 Windows 账号实测。
- QQ 空间评论台可读取说说及一级评论、维护他人 QQ 白名单、创建三类评论草稿并逐条确认后定时发送；发出前会重新核对目标及授权。SnowLuma 2.4.0 的真实评论动作尚待 Windows 实测。

建议先阅读：

1. `docs/01-class-design-review.md`
2. `docs/05-type-system-refactor-guide.md`
3. `docs/02-page-api-map.md`
4. `docs/04-backend-foundation-explainer.md`
5. `docs/06-phase-two-skills-backend.md`
6. `docs/07-phase-two-deployment-detail.md`
7. `docs/08-directory-architecture.md`
8. `docs/09-phase-two-conversations-statistics.md`
9. `docs/10-project-progress.md`
10. `docs/11-runtime-http.md`
11. `docs/12-reference-code-comparison.md`
12. `docs/13-frontend-and-complexity-audit.md`
13. `docs/14-visual-customization-guide.md`
14. `docs/15-frontend-code-design.md`
15. `docs/16-code-review-reading-guide.md`
16. `docs/17-code-compliance-audit.md`
17. `docs/18-phase-three-submission-checkpoint.md`
18. `docs/19-art-assets-integration.md`
19. `docs/20-login-and-liquid-glass.md`
20. `docs/21-web-sandbox-model-boundary.md`
21. `docs/22-minimal-memory-and-local-condensation.md`
22. `docs/23-qq-integration-decision.md`
23. `docs/24-snowluma-private-connector.md`
24. `docs/25-deployment-code-review-checkpoint.md`
25. `docs/26-windows-audit-type-and-interaction-review.md`
26. `docs/27-strong-id-and-snowluma-verification.md`
27. `docs/28-read-only-research-code-review-checkpoint.md`
28. `docs/29-qq-research-command-code-review-checkpoint.md`
29. `docs/30-public-metadata-inspection-checkpoint.md`
30. `docs/31-platform-search-handoff-checkpoint.md`
31. `docs/32-discovery-and-qzone-publishing-checkpoint.md`
32. `backend/src/main/scala/qqbot/`
33. `frontend/src/`
34. `docs/33-windows-start-guide.md`
35. `docs/34-user-experience-and-next-qq-capabilities.md`
36. `docs/35-qzone-comments-and-platform-mentions.md`
37. `docs/36-windows-test-and-code-review-plan.md`
38. `docs/37-snowluma-local-process-checkpoint.md`
39. `docs/38-windows-dsh-run-guide.md`

## 编译

项目使用 JDK 21、Scala 3.4.2、sbt 1.10.0、Node 20.19+/22.12+ 与 PostgreSQL 17。

```bash
sbt compile
sbt test
```

所有面向前端开放的后端 Message 都有同名的前端 API class；内部定时任务 Message 不对前端注册。

前端开发与构建：

```bash
cd frontend
npm ci
npm run dev
```

生产构建使用 `npm run build`。开发服务器会把 `/api` 与 `/health` 代理到 `http://127.0.0.1:8080`。

2026-11-05 的 Windows 11 审计已验证：Scala/TypeScript 构建、10 张表、Web 沙盒、DeepSeek、SnowLuma 连接和真实 QQ 私聊闭环。后续源代码改动仍需重新回归，不能沿用旧审计结论冒充本次版本已验证。

运行配置名称见 `env.example.txt`。后端只读取当前进程的环境变量，不会自动加载该示例文件；真实数据库密码、API Key 和连接令牌不得写入源码或提交包。

Windows 11 首次启动可双击根目录的 `Start-AnonBot.cmd`，由脚本检查依赖和 PostgreSQL、引导安装并打开前后端两个终端。登录后的“连接与设置”页汇总已配置状态与实际验证入口；“已配置”不等于外部服务连通。密码找回本版暂缓。

## 为旧账号设置初始密码

早期版本创建的账号可能没有密码哈希。不要删除账号或开放公共重置接口；请在本机交互式终端中运行一次：

```bash
QQBOT_DB_PASSWORD=local-preview sbt "runMain qqbot.microservices.accounts.admin.SetLegacyPasswordMain <用户名>"
```

密码会在终端中隐藏输入。该命令只会更新密码字段仍为空的旧账号，不能覆盖已有密码。
