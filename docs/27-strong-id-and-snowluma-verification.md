# 强 ID 与 SnowLuma 集成检查点

更新日期：2026-11-05

## 本轮完成内容

十种数据库主键/外键类型的构造器已经设为私有：

- `UserId`、`SessionId`
- `BotId`、`BotTemplateId`、`BotSkillId`
- `DeploymentId`
- `ConversationId`、`MessageId`、`MessageGenerationId`、`BotMemoryId`

业务代码不能再直接写 `BotId(-1)` 或把任意 `Long` 当作有效 ID。HTTP JSON 解码和 Table 行映射都调用对应的 `fromLong`；如果数据库里出现不满足约束的值，会在数据边界明确失败，不让非法值进入领域对象。

这不是把数字“包装得更复杂”，而是让编译器区分用户、Bot、部署、会话和消息，并把“ID 必须为正数”的规则集中在一种类型中。

## SnowLuma 是否已经集成

结论：已经集成到平台代码，不是只有设计文档；当前范围是 OneBot v11 QQ 私聊。群聊事件类型保留，但会在入库和模型调用之前停止。

已存在的闭环：

```text
部署页创建 OneBot 部署
  → 后端生成一次性 ConnectorAccessToken，只保存 ConnectorTokenHash
  → 前端生成 SnowLuma 2.4.0 wsClients 配置
  → SnowLuma 连接 /connectors/onebot/v11/ws
  → 后端校验 Bearer token 与 X-Self-ID
  → OneBotEventDecoder 把 JSON 转成强类型 OneBotMessageEvent
  → 群消息返回 None；私聊进入 HandleOneBotEventMessage
  → 获取/创建 QQPrivate Conversation
  → 复用 GenerateConversationReplyMessage 调用模型并保存消息
  → 生成 send_private_msg OneBotAction
  → WebSocket 回传 SnowLuma
```

连接生命周期也已进入平台：连接成功写 `Running` 和 `lastConnectedAt`，断开写 `Stopped` 和 `lastDisconnectedAt`，收到事件更新 `lastEventAt`；重新生成配置会更换 token 哈希，旧连接不能继续处理消息；删除部署后旧连接同样失效。

前端部署页可以：

- 选择 `SnowLuma · OneBot v11`。
- 输入 SnowLuma 登录的 QQ 号。
- 获取并复制一次性配置。
- 查看连接状态、连接次数和最近连接/断开/事件时间。
- 轮换配置或删除部署。

## 配置与协议验证

本轮对照了用户提供的 SnowLuma 2.4.0 发布包。项目使用的字段与该版本一致：

- `networks.wsClients`
- `url`
- `role: "Universal"`
- `accessToken`
- `messageFormat: "array"`
- `reportSelfMessage: false`
- `reconnectIntervalMs`

新增 `OneBotProtocolSuite`，覆盖五个协议行为：

1. 解码私聊事件。
2. 识别群聊事件。
3. 忽略心跳等非消息事件。
4. 拒绝值为零的 OneBot 消息 ID，同时允许协议中可能出现的负 ID。
5. 编码 `send_private_msg` 回发动作。

## 验证边界

本轮已经验证：

- JDK 21 下 Scala 编译通过。
- 5 个 OneBot 协议测试通过。
- TypeScript 严格检查和 Vite 生产构建通过。
- 公开 API 仍保持 21 个后端 Message 与 21 个前端 API class 一一对应。
- 数据库表仍为 10 张，没有为本次重构增加无意义表。

本轮没有重新启动 Windows SnowLuma，也没有重新发送真实 QQ 私聊。因此准确表述是“SnowLuma 集成代码与协议测试通过”；真实 QQ 闭环仍以旧版 Windows 审计为证，新版本提交前应做一次短回归。
