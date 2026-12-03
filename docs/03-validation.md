# 当前验证记录

## 静态结构

- 164 个 Scala 源文件、106 个顶层 `final case class`、14 个 enum。
- 15 个业务 Message 全部具有真实 `plan(connection)`；其中 14 个注册为公开 API，`ResolveTokenMessage` 只在认证内部使用。
- 6 个业务微服务：accounts、templates、bots、skills、deployments、conversations。
- 9 张 PostgreSQL 表与 9 个同目录 Initializer。
- 没有 `var`、`null`、`???`、TODO 或只返回“未实现”的业务类。
- 没有 Redis、Kafka、Outbox、对象存储等当前需求用不到的目录与依赖。
- 核心业务文本使用语义值类型；裸 `String` 只在 JSON、JDBC、配置和错误说明等边界出现。
- ID 在 Scala 内是不同类型，在 JSON 中编码为普通数字，兼顾类型安全和清晰的前端协议。
- 外部 Request 不接受可信 userId；认证路由根据 token 注入 `UserId`。

## 数据库与 HTTP

- Java 21 与 Scala 3.4.2 全量源文件编译成功；当前机器没有全局 `sbt` 命令，因此本轮使用已缓存的同版本 Scala 编译器直接验证，项目仍以 `build.sbt` 作为正式构建定义。
- PostgreSQL 17.11 成功初始化 9 张表，重复运行 Initializer 保持幂等。
- 已验证健康检查、注册、错误密码拒绝、密码登录、登录 token 获取当前用户、模板、创建 Bot、修改人设、技能添加/启停、Pending 部署、Bot 详情、会话读取和统计。
- 已验证 400、401、403、404、409 错误边界与事务回滚。
- 已验证未运行 Ollama 时模型请求返回 HTTP 200 + `failed/provider_unavailable`，没有伪造回复。
- 已验证相同 `ClientRequestId` 第二次调用只增加尝试次数，不重复写入用户消息或生成记录。

## React 前端

- 10 个主页面覆盖登录/注册、工作台、模板、创建、总览、人设、技能、沙盒记录、部署配置和统计。
- 14 个前端业务 API Message 类与后端 14 条公开路由一一对应。
- TypeScript 类型检查和 Vite 生产构建已通过。
- 沙盒已接通真实 Provider 边界；未配置 DeepSeek 且本机 Ollama 未运行时明确显示失败与重试状态。QQ 启停仍明确禁用。
- 第三阶段新增工作台 8 步流程和工坊助手后，TypeScript 类型检查与 Vite 生产构建通过。
- 已在真实浏览器中验证工作台、模板导航、助手展开/收起和按路由切换提示；临时预览用户验证后已删除。
- 已验证原始 10 MB 视频背景在浏览器中成功解码为 1600×914，`readyState=4`，并处于静音、循环、实际播放状态。
- 已验证首次访问启动动画、完整欢迎页立绘、视频背景与响应式布局；浏览器控制台无 error/warn。
- 登录/注册双入口已完成 TypeScript 检查和生产构建；液体玻璃样式来自用户提供资源包的 MIT 项目参数，未执行资源包内脚本。

## 当前外部边界

QQ Official Bot / OneBot 的真实连接、流式输出、后台任务队列、长期记忆、精细限流和费用控制仍属于后续阶段。模型 Provider、消息写入、短期上下文、失败状态和幂等重试已经成为真实 API；当前机器没有 Ollama，且未配置 DeepSeek 密钥，因此没有报告未经验证的模型成功回复。
