# Windows 审计修复、项目类型与前后端交互讲解

更新日期：2026-11-05

## 1. 审计结论如何理解

Windows 11 审计实际观察到四层结果：

- Scala 编译、TypeScript 严格检查、前端生产构建通过。
- PostgreSQL 初始化 10 张表，认证、Web 沙盒、失败/重试/幂等和最小记忆闭环通过。
- SnowLuma 完成带 token 与 `X-Self-ID` 的 OneBot v11 反向 WebSocket 连接。
- 一条真实 QQ 私聊完成“事件 → 入库 → DeepSeek → 保存回复 → QQ 回发”。

这证明被审计版本在该 Windows 环境中跑通，不表示任意新版本、任意 QQ 版本或长期运行都一定成功。本轮修复后重新做了静态构建；SnowLuma 和真实 QQ 仍应在 Windows 上做一次短回归。

审计中唯一明确的提交失败是原压缩包包含 `node_modules` 与 `target`。项目新增 `scripts/package-source.mjs`，按白名单生成干净源码目录，不复制依赖、编译产物、编辑器配置、日志、数据库、SnowLuma 或秘密配置。

## 2. 这是什么类型的项目

它是一个“前后端分离的全栈 Web 系统 + 外部 QQ 连接器”，部署形态上是模块化单体，不是多个独立进程的真正微服务集群：

```text
React / TypeScript 单页应用
        ↓ HTTP/JSON
Scala 3 + http4s 模块化后端
        ↓ JDBC
PostgreSQL

SnowLuma / OneBot v11
        ↓ 反向 WebSocket
同一个 Scala 后端
```

`microservices/accounts`、`bots`、`skills`、`conversations`、`deployments`、`templates` 表示按业务领域进行逻辑拆分；它们共享同一个 sbt 工程、HTTP 服务器和数据库连接池。因此答辩时应说“按微服务边界组织、集中部署的模块化后端”，不要说已经部署了六个独立微服务。

## 3. 类型系统体现在哪里

### 3.1 值类型阻止字符串混用

后端没有把所有字段都当作 `String` 或 `Long`：

- 身份：`UserId`、`Username`、`UserToken`、`TokenHash`。
- Bot：`BotId`、`BotName`、`BotPersona`、`SystemPrompt`。
- 对话：`ConversationId`、`MessageId`、`ClientRequestId`、`MessageContent`。
- 部署：`DeploymentId`、`ExternalBotId`、`ConnectorAccessToken`、`ConnectorTokenHash`。
- 可观测性：`ConnectionAttemptCount`、`DeploymentErrorMessage`、`Timestamp`。

它们底层可能仍由字符串或数字保存，但构造时已经验证格式，编译器也不允许把 `UserToken` 当作 `ConnectorAccessToken` 传入。这就是老师所说的“不要直接操作裸字符串”：不是禁止文本，而是让文本在进入业务逻辑前获得明确语义和约束。

### 3.2 `enum` 表达有限状态

`UserRole`、`BotStatus`、`ConversationChannel`、`MessageRole`、`MessageGenerationStatus`、`GenerationFailureCode`、`ChatPlatform` 和 `DeploymentStatus` 都是封闭枚举。业务代码使用 `match` 穷尽处理，数据库使用 `CHECK` 约束，前端使用字符串联合类型表达同一组值。

例如模型失败不再只有含义模糊的 `request_rejected`：

- `invalid_api_key`
- `insufficient_balance`
- `rate_limited`
- `provider_unavailable`
- `timeout`
- `request_rejected`
- `invalid_response`

### 3.3 `final case class` 表达复合对象

`BotProfile`、`Conversation`、`ChatMessage`、`MessageGeneration`、`BotMemory` 和 `BotDeployment` 是不可变领域对象。修改数据库以后返回一个新的对象值，而不是在任意位置修改共享 `var`。

API 请求/响应与领域对象分开。例如 `SendSandboxMessageRequest` 是 HTTP 输入形状，`SendSandboxMessageMessage` 是经过可信身份转换后的可执行消息，`SendSandboxMessageResponse` 是前端需要的返回形状。

### 3.4 `trait APIMessage[Response]` 表达可执行协议

每个操作只有一个必要入口：

```scala
plan(connection: Connection): IO[Response]
```

构造参数表达输入类型，`Response` 表达输出类型，`IO` 明确标记数据库、网络或时间等副作用。纯值对象不包含 SQL、HTTP 或 token 验证。

## 4. 前后端如何交互

以 Web 沙盒发送消息为例：

```text
ConversationReader 用户点击发送
  → useSandboxPage 生成 ClientRequestId，并进入 submitting
  → 前端 SendSandboxMessageMessage.send()
  → sendAPI 计算路由名 sendsandboxmessage，附加 Bearer token
  → POST /api/sendsandboxmessage + JSON
  → HttpApiRoutes 解码 JSON、提取但不信任 token
  → ConversationsRoutes 调 ResolveTokenMessage 得到可信 UserId
  → 构造后端 SendSandboxMessageMessage
  → plan(connection) 检查 Bot 所有权并取得 WebSandbox Conversation
  → GenerateConversationReplyMessage 负责幂等、上下文、模型与持久化
  → Table 的公开方法执行私有 SQL
  → Circe 把 SendSandboxMessageResponse 编码为 JSON
  → 前端把响应写入 hook 状态
  → React 根据 completed / failed 自动重绘
```

关键安全点是：浏览器只提供 token，不能直接提供可信 `userId`。可信身份只在后端 Routes 边界通过会话表解析得到。

QQ 私聊走另一条入口，但复用同一回复业务：

```text
SnowLuma OneBot 私聊事件
  → OneBotWebSocketRoutes 校验连接 token + X-Self-ID
  → 记录 lastEventAt
  → HandleOneBotEventMessage
  → 获取或创建 QQPrivate Conversation
  → 从 deploymentId + OneBot messageId 派生稳定 ClientRequestId
  → GenerateConversationReplyMessage
  → 保存 user / generation / bot message
  → OneBotAction.sendPrivateMessage
  → SnowLuma 回发 QQ
```

Web 沙盒和 QQ 没有复制两套模型逻辑；它们只负责各自的入口和身份边界，然后复用 `GenerateConversationReplyMessage`。

## 5. 前后端对齐情况

当前契约为：

- 21 个公开后端 Message。
- 21 个同名的前端 API class。
- 24 个后端业务 API Message；额外 3 个仅供后端内部组合。
- 10 张 PostgreSQL 业务表。
- 11 个前端路由页面，其中 onboarding 是登录/注册入口，其余是业务工作流。

对齐不是要求 Scala 和 TypeScript 使用相同语法，而是要求 JSON 字段名、枚举字符串、可空性和响应结构一致。Scala 的 `Option[T]` 对应 TypeScript 的 `T | null`，Scala enum 的编码字符串对应 TypeScript 联合类型。

## 6. 本轮修复及刻意不做的内容

已修复：

- 区分 Key 无效、余额不足、限流、服务不可用和普通请求拒绝。
- 部署增加最近连接、断开、事件时间与连接次数；前端直接展示。
- 连接器事件异常写入脱敏 `lastError`，下一次成功事件自动清除。
- 群消息继续不入库、不调模型，但写一条不含正文和发送者的 info 日志。
- SnowLuma `statusCommand` 默认关闭。
- 新增白名单源码打包和静态验证脚本。
- 修正 README 的路由数量、版本要求、Windows 实测边界与环境变量说明。

没有机械采用的审计建议：

- 不让连接 token 可回看：数据库继续只保存哈希；丢失时轮换，这是安全边界。
- 不把 DeepSeek Key 直接明文存数据库：课程版继续使用进程环境变量，避免增加密钥管理表和主密钥生命周期。
- 不增加无必要的 connector/audit/config 表；当前 10 张表仍能解释清楚。
- 暂不实现富文本、多模态、限流、SSE、版本回滚等产品化功能，它们超出本次类定义与前后端基础作业范围。
