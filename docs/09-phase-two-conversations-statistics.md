# 第二阶段：会话、消息与统计

## 1. 本次补充的真实能力

本次新增两张表和两条可调用 API：

```text
conversations
  -> ChatMessageTable 通过 conversation_id 保存消息
  -> ListConversationMessagesMessage 读取某次会话

bots
  -> conversations 统计会话数和最后活跃时间
  -> chat_messages 统计消息总数
  -> bot_deployments 统计启动中或运行中的部署数
  -> GetBotStatisticsMessage 返回聚合结果
```

这两条链路只使用本地 PostgreSQL 数据，因此不需要伪造 QQ 平台或大模型已经接通。

## 2. 类定义如何讲

### 2.1 会话不是字符串集合

`Conversation` 把一次对话定义为一个明确对象：

```scala
final case class Conversation(
  id: ConversationId,
  botId: BotId,
  deploymentId: Option[DeploymentId],
  externalChatId: Option[ExternalChatId],
  channel: ConversationChannel,
  title: ConversationTitle,
  createdAt: Timestamp,
  lastMessageAt: Timestamp
)
```

`ConversationChannel` 是封闭枚举，不能随便写成任意字符串。`ExternalChatId` 和 `ConversationTitle` 虽然底层保存字符串，但构造时统一检查长度；`Option` 明确表达 Web 沙盒会话可以没有外部平台 ID。

### 2.2 消息角色是有限状态

`ChatMessage.role` 使用 `MessageRole.User / Bot / System`，而不是让各处分别比较 `"user"`、`"assistant"` 或 `"bot"`。Scala 枚举和数据库 CHECK 使用同一组合法值。

### 2.3 Request 不能携带可信用户身份

前端只发送：

```scala
ListConversationMessagesRequest(conversationId)
GetBotStatisticsRequest(botId)
```

`ConversationsRoutes` 先把 token 转换为可信 `UserId`，再构造内部 Message。Message 根据 Conversation 找到 Bot，或直接找到 Bot，并检查 `bot.ownerId == trustedUserId`。因此用户不能通过在 JSON 中伪造 `userId` 越权读取别人的聊天记录。

## 3. 数据库约束

`conversations` 的关键约束：

- `bot_id` 必须指向真实 Bot，删除 Bot 时级联删除会话。
- `deployment_id` 可以为空；删除部署时保留会话，但把该字段设为空。
- `channel` 只能是 `web_sandbox / qq_group / qq_private`。
- `external_chat_id` 若存在，长度为 1 到 200，并在同一频道维度保持唯一。

`chat_messages` 的关键约束：

- 每条消息必须属于真实 Conversation。
- `role` 只能是 `user / bot / system`。
- 消息内容去除首尾空白后长度为 1 到 8000。
- 查询索引按 `conversation_id, created_at, id` 排列，保证常用读取路径有明确顺序。

## 4. 为什么没有实现发送沙盒消息

项目没有为了凑齐流程而定义空的 `SendSandboxMessage`。真实实现至少还需要：

1. 选择并调用大模型适配器。
2. 明确用户消息已写入、模型调用失败时如何补偿。
3. 保存 Bot 回复并更新 `last_message_at`。
4. 定义超时、重试、限流和费用边界。

如果当前直接返回一段固定文本或强行标记成功，演示看似完整，实际上会把不存在的外部能力伪装成已实现能力，这与课程要求的清晰类型和副作用边界相冲突。
