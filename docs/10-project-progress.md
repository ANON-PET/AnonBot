# 当前项目进展说明

更新日期：2026-11-01

## 1. 当前定位

这是一个可运行的 Scala 3 + React 教学型前后端系统。重点是用类型表达业务概念、用 Message 展示业务流程、用 Table 封装数据库操作，并让前端只调用后端真实存在的 API。

## 2. 规模审查结论

| 项目 | 当前数量 | 结论 |
| --- | ---: | --- |
| 业务微服务 | 6 | 每个都有独立对象或数据所有权，没有空服务 |
| 数据库表 | 9 | 新增一张必要的模型生成状态表；没有缓存/日志等无关表 |
| 业务 Message | 15 | 14 个公开 API + 1 个内部 token 解析，全部有实现 |
| 公开 API | 14 | 新增真实沙盒发送；仍无 QQ 平台占位 API |
| Scala 顶层 case class | 106 | 新增模型请求、失败、幂等 ID 与生成状态强类型；一类一义 |
| enum | 14 | 新增 Provider、生成状态与失败码等真实有限状态 |
| React 主页面 | 10 | 对应约十页作业要求 |

原先三组未实现的部署启停与沙盒发送类型已删除。强类型 ID 保留在 Scala 编译期，但 JSON 使用普通数字，避免前端出现 `{ value: 1 }` 这种不必要结构。

## 3. 已完成后端

- `infrastructure / microservices / routes / shared` 顶层分工。
- 6 个业务微服务及其领域对象、值类型和枚举。
- 9 张 PostgreSQL 表、约束、索引和 Initializer。
- `APIMessage.plan(connection)`、服务 Routes、全局 Routes。
- Bearer token → hash → session → 可信 `UserId` 的身份链路。
- 注册、PBKDF2 密码登录、模板、Bot、人设、技能、Pending 部署、详情、会话读取和统计。
- Web 沙盒真实发送边界、短期上下文、DeepSeek/Ollama 适配器、消息保存、幂等和失败重试。
- http4s 入口、HikariCP 连接池、环境配置与结构化错误响应。

## 4. 已完成前端

- React 19 + TypeScript + Vite。
- Zustand 只保存 token 和当前用户，不把所有服务数据塞入一个全局 store。
- `src/apis/<service>/` 拥有自己的 `objects.ts` 与 API Message 文件。
- 每个前端 Message 提供 `send(): Promise<Response>`，统一发送层自动处理名称、token 和错误。
- 私有 Zustand store 只通过明确的 `use/set/get` 函数访问。
- 复杂页面已拆为 `hooks / functions / components`，`index.tsx` 只保留高层页面骨架。
- 路由 ID 和会话 ID 在前端边界统一转换并检查，非法值不会进入 API Message。
- 人设保存和部署创建使用可辨识联合状态，成功、失败和提交中不会组合成矛盾状态。
- 响应式侧栏和 10 个业务页面。
- 表单、加载、错误、空状态和状态标签等共享组件。
- TypeScript 检查与生产构建通过。
- ID 解码、数据库领域约束和统一前端错误边界已进一步收紧，详情见 `docs/17-code-compliance-audit.md`。
- 工作台新增 8 步创建路径，并直接连接模板、创建、人设、技能、沙盒、部署和记录页面。
- 引入可折叠、随页面切换说明的工坊助手；展示状态保持在组件内部，不污染业务 Store。
- 用户提供的美术资源已压缩为轻量 WebP，并保留完整署名、NOTICE 和 CC BY-NC-SA 4.0 许可。
- 用户指定的原始 10 MB 视频皮肤已作为欢迎页和登录后页面的全屏循环背景，并保留 MIT 许可说明。
- 资源包中的启动视频、完整立绘、品牌图标、边框、角花、徽记和沙盒装饰已统一整合，见 `docs/19-art-assets-integration.md`。
- 欢迎页新增登录/注册双入口，并将用户提供的 liquid UI 参数适配为轻量 CSS 液体玻璃交互框，见 `docs/20-login-and-liquid-glass.md`。

## 5. 有意未实现

- QQ Official Bot / OneBot 的真实连接、回调和状态同步。
- 流式输出、后台任务队列、精细限流、费用和内容安全。
- 自动化端到端测试。

当前前端不会伪造这些能力：部署只创建 `Pending` 记录；沙盒只有在真实 Provider 返回内容时才显示 Bot 回复。

## 6. 下一步

当前已经到达适合提交 v1 并进行课堂 Code Review 的停点，具体范围见 `docs/18-phase-three-submission-checkpoint.md`。之后若继续开发，建议只选择一个外部方向：优先完成 Web 沙盒模型适配器，再考虑 QQ 平台适配器。
