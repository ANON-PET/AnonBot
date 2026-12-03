# QQ 接入路线决定

更新日期：2026-11-04

## 当前决定

课程版本使用独立运行在 Windows 11 x64 上的 SnowLuma 2.4.0，通过 OneBot v11 反向 WebSocket 接入 Scala 后端。SnowLuma 不属于本项目源码，也不能放入课程提交包；本项目只实现标准消息边界。

第一版范围：

- 只处理 QQ 私聊消息。
- `ConversationChannel.QQGroup` 和 OneBot 群消息类型继续保留。
- 群消息默认关闭；收到群事件时不保存、不调用模型、不回复。
- 先由用户在 Windows 上自行完成一个测试 QQ 的真实联调。

这条路线是项目需求决定，不是课件强制要求。课件和代码规范决定的是强类型、API/Table/Routes 边界以及副作用位置。

## SnowLuma 2.4.0 已确认字段

反向 WebSocket 位于 `networks.wsClients`：

- 地址：`url`
- 令牌：`accessToken`
- 角色：`role = Universal`
- 消息格式：`messageFormat = array`
- 自身消息：`reportSelfMessage = false`
- 重连：`reconnectIntervalMs = 5000`

SnowLuma 自动处理心跳；不需要增加另一个“开启事件上报”字段。Scala 后端地址默认为：

```text
ws://127.0.0.1:8080/connectors/onebot/v11/ws
```

## 安全边界

- 部署 API 生成 32 字节随机连接令牌。
- 明文令牌只在创建成功的响应中出现一次。
- PostgreSQL 只保存 SHA-256 哈希。
- WebSocket 握手同时校验 Bearer token 与 SnowLuma 的 `X-Self-ID`。
- QQ 号、Cookie、扫码信息和登录数据库不进入本项目。
- SnowLuma 二进制不复制进项目、作业包、安装器或 Docker 镜像。

非官方协议方案存在账号风控和平台规则风险，不能描述为规避检测或零风险。课程演示应使用专门的测试账号，并避免高频自动操作。

## 消息主链路

```text
SnowLuma 私聊事件
  -> OneBot WebSocket Routes 验证连接
  -> HandleOneBotEventMessage
  -> QQPrivate Conversation
  -> GenerateConversationReplyMessage
  -> 人设 + 技能 + 短期上下文 + 长期记忆
  -> DeepSeek（Ollama 可先整理上下文）
  -> 保存用户消息、回复和生成状态
  -> OneBot send_private_msg action
  -> SnowLuma 发送 QQ 私聊回复
```

OneBot 消息 ID 允许负数，因此后端使用“非零有符号 ID”。部署 ID 与 OneBot 消息 ID 会派生稳定的 `ClientRequestId`，重连重放不会重复生成同一条回复。

## 尚未验证

- Windows 上 SnowLuma 真实登录与反向 WebSocket 握手。
- 真实 QQ 私聊事件字段和发送返回值。
- DeepSeek/Ollama 在 Windows 环境中的网络和性能。
- 断网、重连、QQ 风控和长时间运行。

这些结果只能在用户自己的测试环境中验证，当前不能报告为已成功上线。
