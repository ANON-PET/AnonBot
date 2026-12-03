# 后端基础讲解稿与 Code Review 指南

## 1. 本阶段实现范围

本阶段实现一条薄而完整的后端链路：

```text
注册用户并取得 token
  -> 路由器验证 token 并得到可信 UserId
  -> 浏览 Bot 模板
  -> 从模板创建 Bot
  -> 修改 BotPersona
  -> 查询当前用户拥有的 Bot
  -> 添加技能并启用或停用技能
  -> 创建部署记录并查看聚合详情
  -> 读取有权访问的会话消息并查看 Bot 统计
```

技能配置、部署记录创建、Bot 聚合详情、会话消息读取和统计查询已经实现，React 页面也已接入这些真实 API。技能实际运行、QQ 网络连接启停和对话模型调用仍未实现；项目没有为它们预建空类型。

## 2. 如何向老师讲类型系统

### 2.1 基础值不直接混用

数据库中的 ID 最终都是 `BIGINT`，但 Scala 中分别定义为：

```scala
final case class UserId(value: Long)
final case class BotId(value: Long)
final case class BotTemplateId(value: Long)
```

因此 `CreateBotMessage` 的 `trustedUserId` 不能误传为 `BotId`。类型系统在编译阶段阻止这类错误。

### 2.2 复合对象用 case class 表达

`BotPersona` 表达机器人的人设：

```scala
final case class BotPersona(
  background: PersonaBackground,
  personality: PersonalityDescription,
  speakingStyle: SpeakingStyle,
  groupRole: GroupRoleDescription,
  systemPrompt: SystemPrompt
)
```

这些类型内部可以用字符串保存内容，但类型名称保留了业务含义。`BotProfile` 再组合 `UserId`、`BotTemplateId`、`BotPersona` 和 `BotStatus`，形成完整领域对象。对象通过组合构建，不依赖含义不清的字符串 Map。

### 2.3 有限状态用 enum 封闭

```scala
enum BotStatus:
  case Draft
  case Ready
  case Running
  case Stopped
  case Failed
```

数据库用 CHECK 约束保存相同的有限集合。Scala 类型与数据库约束共同保护状态合法性。

### 2.4 行为通过 trait 形成统一契约

```scala
trait APIMessage[Response]:
  def plan(connection: Connection): IO[Response]
```

每个业务操作都必须明确自己的 Response。例如：

```scala
final case class CreateBotMessage(...)
    extends APIMessage[CreateBotResponse]
```

调用者从类型上知道该操作返回 `CreateBotResponse`，不用运行后再猜测 JSON 结构。

### 2.5 外部 Request 与内部 Message 有意不同

前端创建 Bot 时发送：

```scala
final case class CreateBotRequest(
  templateId: Option[BotTemplateId],
  name: BotName,
  avatarUrl: Option[AvatarUrl]
)
```

后端内部执行的是：

```scala
final case class CreateBotMessage(
  trustedUserId: UserId,
  templateId: Option[BotTemplateId],
  name: BotName,
  avatarUrl: Option[AvatarUrl]
)
```

前端不能提交并让后端信任 `userId`。`AuthenticatedRoute` 先用 token 调用 `ResolveTokenMessage`，再把可信 `UserId` 注入 Message。这是类型设计表达的身份边界。

## 3. Table 与领域对象如何对应

当前实现八张表：

| Table | 领域对象 | 关键约束 |
| --- | --- | --- |
| `user_accounts` | `UserAccount` | username 唯一、角色 CHECK |
| `user_sessions` | `UserSession` | token hash 唯一、外键、过期时间 |
| `bot_templates` | `BotTemplate` | 模板名唯一、类别 CHECK |
| `bots` | `BotProfile` | owner/template 外键、状态 CHECK、同一用户 Bot 名唯一 |
| `bot_skills` | `BotSkill` | bot 外键、技能类型 CHECK、同一 Bot 技能名唯一 |
| `bot_deployments` | `BotDeployment` | bot 外键、平台与状态 CHECK、同一 Bot 每个平台唯一 |
| `conversations` | `Conversation` | bot/deployment 外键、频道 CHECK、外部会话唯一 |
| `chat_messages` | `ChatMessage` | conversation 外键、角色 CHECK、内容长度限制 |

每张表独立文件夹：

```text
tables/
  BotProfileTable/
    BotProfileTable.scala
    BotProfileTableInitializer.scala
```

Initializer 管理建表、外键、索引、CHECK 和演示模板。Table 的每个公开方法都把私有 SQL、参数绑定、执行和行映射封装在一起。

例如调用方只能使用：

```scala
BotProfileTable.findById(connection, botId)
```

调用方无法取得 `findByIdSql`，也不能传入任意 SQL。

## 4. plan 如何组合副作用

以 `CreateBotMessage.plan` 为例：

1. JSON Decoder 把外部字符串转换并校验为 `BotName`、`AvatarUrl`。
2. 根据 `BotTemplateId` 查找模板。
3. 从模板取得 `BotPersona`，无模板时使用明确的空人设值对象。
4. 调用 `BotProfileTable.insert`。
5. 返回 `CreateBotResponse`。

这些数据库副作用都在 `IO` 中按顺序组合。Message 描述业务流程，Table 只处理持久化。

## 5. 路由层如何保持精简

每个服务只有一个 Routes 对象：

```text
AccountsRoutes
TemplatesRoutes
BotsRoutes
SkillsRoutes
DeploymentsRoutes
ConversationsRoutes
```

`ApplicationRoutes` 合并服务列表，`APIMessageRouter` 根据自动推导的 API 名称查找路由。路由名称由 Message 类型名移除 `Message` 后转小写：

```text
CreateBotMessage -> createbot
ListMyBotsMessage -> listmybots
```

每个请求都经过同一个事务边界。成功时 commit，失败时 rollback。如果调用方已经开启事务，路由器会沿用现有事务。

## 6. token 转换过程

```text
请求携带原始 token
  -> AuthenticatedRoute
  -> ResolveTokenMessage(UserToken)
  -> TokenHashing.sha256
  -> UserSessionTable.findActiveUserIdByTokenHash
  -> 可信 UserId
  -> 构造业务 Message
  -> message.plan(connection)
```

数据库只保存 token hash。注册或登录成功时返回新的原始 token，后续请求只携带 token；数据库仍只保存它的 hash。

## 7. Code Review 建议顺序

1. `infrastructure/api/APIMessage.scala`
2. `microservices/accounts/objects/` 与 `microservices/bots/objects/`
3. `microservices/bots/objects/apiTypes/CreateBotRequest.scala`
4. `microservices/bots/api/CreateBotMessage.scala`
5. `microservices/bots/tables/BotProfileTable/`
6. `microservices/accounts/api/ResolveTokenMessage.scala`
7. `infrastructure/routing/RegisteredRoute.scala`
8. 各微服务的 `routes/` 与顶层 `routes/ApplicationRoutes.scala`
9. `microservices/skills/api/AddBotSkillMessage.scala` 与 `microservices/skills/tables/BotSkillTable/`

检查时重点问：

- 每个重要概念是否有独立类型？
- 固定状态是否使用 enum？
- Request、Message、Response 的职责是否清楚？
- 前端能否伪造可信 userId？
- SQL 是否只存在于所属 Table？
- `plan` 是否展示主要业务步骤？
- Table 是否混入了权限或业务工作流？
- 数据库约束是否与 Scala 状态一致？

## 8. 当前阶段边界

项目已经移除 `PhaseOnePlan` 与部署启停占位 Message。当前 15 个 Message 都有真实 `plan`：14 个属于公开路由，`ResolveTokenMessage` 仅供认证过程内部使用；沙盒发送通过真实模型 Provider 执行。

未来增加外部能力时，应同时增加适配器、Message、Request/Response、路由与失败处理，而不是先增加无法执行的类。
