# 第一阶段类定义评审

## 1. 产品边界

QQ 群数字成员工坊允许用户从模板创建 Bot，编辑名字、头像、人设和群内职责，添加技能，查看已有会话记录，然后创建部署配置并查看统计。真实试聊与 QQ 启停需要外部适配器，不属于当前实现范围。

第一阶段只确认“系统中有什么类型、这些类型属于谁、如何互相关联”。数据库结构、API 实现和页面代码在类设计确认后继续。

## 2. 服务划分

| 服务 | 维护职责 | 核心对象 |
| --- | --- | --- |
| `infrastructure` | API 契约、数据库初始化与共享路由机制 | `APIMessage`、`NoRequestMessage`、`APIMessageRouter` |
| `shared` | 真正跨服务的基础模型 | `BackendError`、`Timestamp` |
| `accounts` | 用户身份、角色与会话 | `UserId`、`UserAccount`、`UserRole`、`UserSession`、`UserToken` |
| `bots` | Bot 基本资料和人设 | `BotId`、`BotProfile`、`BotPersona`、`BotStatus` |
| `templates` | 可复用的人设模板 | `BotTemplateId`、`BotTemplate`、`TemplateCategory` |
| `skills` | Bot 可配置技能 | `BotSkillId`、`BotSkill`、`SkillType` |
| `deployments` | Bot 与聊天平台的部署关系 | `DeploymentId`、`BotDeployment`、`ChatPlatform`、`DeploymentStatus` |
| `conversations` | 沙盒和 QQ 中的会话与消息 | `ConversationId`、`MessageId`、`Conversation`、`ChatMessage` |

`accounts` 到 `conversations` 位于 `microservices/`，服务归属表示维护责任。公开对象可以被其他服务引用，公开 Message 和 Table 方法也可以跨服务调用。`infrastructure` 和 `shared` 是技术层，不是业务微服务。

## 3. 类关系

```mermaid
classDiagram
  class UserAccount {
    UserId id
    Username username
    DisplayName displayName
    UserRole role
  }

  class UserSession {
    SessionId id
    UserId userId
    Timestamp expiresAt
  }

  class BotProfile {
    BotId id
    UserId ownerId
    BotTemplateId templateId
    BotName name
    Option~AvatarUrl~ avatarUrl
    BotPersona persona
    BotStatus status
  }

  class BotTemplate {
    BotTemplateId id
    TemplateName name
    TemplateCategory category
    BotPersona defaultPersona
  }

  class BotSkill {
    BotSkillId id
    BotId botId
    SkillType skillType
    Boolean enabled
  }

  class BotDeployment {
    DeploymentId id
    BotId botId
    ChatPlatform platform
    DeploymentStatus status
  }

  class Conversation {
    ConversationId id
    BotId botId
    DeploymentId deploymentId
    ConversationChannel channel
  }

  class ChatMessage {
    MessageId id
    ConversationId conversationId
    MessageRole role
    MessageContent content
  }

  UserAccount "1" --> "0..*" BotProfile : owns
  UserAccount "1" --> "0..*" UserSession : authenticates
  BotTemplate "0..1" --> "0..*" BotProfile : creates
  BotProfile "1" --> "0..*" BotSkill : enables
  BotProfile "1" --> "0..*" BotDeployment : deploys
  BotProfile "1" --> "0..*" Conversation : chats
  BotDeployment "0..1" --> "0..*" Conversation : carries
  Conversation "1" --> "0..*" ChatMessage : contains
```

## 4. 领域值类型

以下 ID 使用不同类型，防止把一种 ID 误传给另一种 API：

- `UserId`
- `SessionId`
- `BotId`
- `BotTemplateId`
- `BotSkillId`
- `DeploymentId`
- `ExternalBotId`
- `ConversationId`
- `MessageId`
- `ExternalChatId`

业务文本同样不再直接混用裸 `String`。例如 `Username`、`DisplayName`、`BotName`、`AvatarUrl`、`MessageContent` 和五种人设字段都有自己的值类型。它们的伴生对象负责规范化、长度检查和 JSON 解码；创建成功后，内部代码就可以相信这些值已经满足规则。

`Timestamp` 内部保存 `java.time.Instant`；ISO-8601 字符串只在 JSON 边界解析和输出。因此业务代码不会到处操作时间字符串。

## 5. 封闭状态

| 枚举 | 状态 |
| --- | --- |
| `UserRole` | `Creator`、`Admin` |
| `BotStatus` | `Draft`、`Ready`、`Running`、`Stopped`、`Failed` |
| `TemplateCategory` | `Community`、`Study`、`Entertainment`、`Companion` |
| `SkillType` | `QuestionAnswer`、`Reminder`、`Poll`、`GroupGame`、`DailySummary` |
| `ChatPlatform` | `QQOfficialBot`、`OneBotV11`、`WebSandbox` |
| `DeploymentStatus` | `Pending`、`Starting`、`Running`、`Stopped`、`Failed` |
| `ConversationChannel` | `WebSandbox`、`QQGroup`、`QQPrivate` |
| `MessageRole` | `User`、`Bot`、`System` |

所有枚举在同名伴生对象中定义 `toString`、`fromString`、Circe Encoder 和 Decoder。

## 6. API Message 清单

| 服务 | Message | 输入 | Response |
| --- | --- | --- | --- |
| accounts | `RegisterUserMessage` | username、displayName | `RegisterUserResponse` |
| accounts | `GetCurrentUserMessage` | trustedUserId | `GetCurrentUserResponse` |
| accounts（内部） | `ResolveTokenMessage` | userToken | `UserId` |
| templates | `ListBotTemplatesMessage` | 无 | `ListBotTemplatesResponse` |
| bots | `CreateBotMessage` | trustedUserId、templateId、name、avatarUrl | `CreateBotResponse` |
| bots | `UpdateBotPersonaMessage` | trustedUserId、botId、persona | `UpdateBotPersonaResponse` |
| bots | `ListMyBotsMessage` | trustedUserId | `ListMyBotsResponse` |
| bots | `GetBotDetailMessage` | trustedUserId、botId | `GetBotDetailResponse` |
| skills | `AddBotSkillMessage` | trustedUserId、botId、技能定义 | `AddBotSkillResponse` |
| skills | `SetBotSkillEnabledMessage` | trustedUserId、skillId、enabled | `SetBotSkillEnabledResponse` |
| conversations | `ListConversationMessagesMessage` | trustedUserId、conversationId | `ListConversationMessagesResponse` |
| conversations | `GetBotStatisticsMessage` | trustedUserId、botId | `GetBotStatisticsResponse` |
| deployments | `CreateDeploymentMessage` | trustedUserId、botId、platform、externalBotId | `CreateDeploymentResponse` |

`trustedUserId` 表示路由器已经完成令牌验证。后续外部请求不会直接把前端自报的 userId 当作可信身份。

清单保留 15 个有真实 `plan` 的 Message：14 个外部 API（含密码登录和沙盒发送），加 1 个内部 token 解析。QQ 启停尚无适配器，因此不先定义空 Message。

## 7. 有意不放入公开类的内容

- QQ App Secret、访问令牌等敏感凭据。
- SQL、数据库行映射和连接配置。
- 随机 ID 生成。
- 权限检查实现。
- Docker、云服务器和进程管理细节。
- 大模型供应商密钥。

这些内容将在后续阶段由所属服务的私有实现或系统基础设施负责。

## 8. 本阶段需要确认的决定

- Bot 的人设是否保留四个字段：背景、性格、说话风格、群内职责。
- 技能第一版是否只支持五类固定技能。
- 部署第一版是否只真正实现 `QQOfficialBot` 与 `WebSandbox`。
- 对话统计是否保留消息数、会话数、活跃部署数和最后活跃时间。
- 正式部署时，注册是否继续开放给所有用户，还是改为邀请制。

确认这些问题后，再设计数据库字段和 Table 方法。
