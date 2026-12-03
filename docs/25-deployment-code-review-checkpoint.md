# 部署链路 Code Review 检查点

更新日期：2026-11-04

## 这次停在哪里

本轮只完善 SnowLuma/OneBot 部署生命周期，没有继续实现群聊回复、SSE、复杂监控或新的数据库表。

完成内容：

1. 创建 OneBot 部署时返回一次性 SnowLuma 配置。
2. 数据库只保存连接令牌哈希。
3. 反向 WebSocket 同时校验 token 与 `X-Self-ID`。
4. 第一版只处理 QQ 私聊；群事件被识别后忽略。
5. 可以重新生成连接配置，旧 token 立即失效。
6. 可以删除部署，旧连接立即停止处理消息。
7. 前后端新增的两个公开 Message 一一对齐。

## 推荐阅读顺序

### 1. 先看类型

- `deployments/objects/ConnectorAccessToken.scala`
- `deployments/objects/ConnectorTokenHash.scala`
- `deployments/objects/apiTypes/OneBotDeploymentSetup.scala`
- `deployments/objects/onebot/OneBotMessageEvent.scala`

讲解重点：明文 token、哈希、部署 ID、QQ 用户 ID 和 OneBot 消息 ID 是不同类型，不能混用普通字符串。

### 2. 再看三个公开操作

- `CreateDeploymentMessage.scala`
- `RegenerateOneBotSetupMessage.scala`
- `DeleteDeploymentMessage.scala`

讲解重点：Message 的构造参数表达输入，`plan(connection)` 显示权限检查、平台检查和数据库副作用顺序。没有增加只做转发的 Service 层。

### 3. 看 Table 边界

- `BotDeploymentTable.scala`
- `BotDeploymentTableInitializer.scala`

讲解重点：SQL 是私有值；公开方法返回 `IO[T]`；令牌轮换复用现有 `bot_deployments` 表，没有为了形式增加凭据表。

### 4. 看 WebSocket 安全边界

- `OneBotWebSocketRoutes.scala`
- `OneBotEventDecoder.scala`
- `HandleOneBotEventMessage.scala`

讲解重点：Routes 只做握手、解码、身份确认和消息转交。每个事件都重新检查 token 哈希，因此旧连接在 token 轮换或部署删除后不能继续工作。

### 5. 最后看前端

- `apis/deployments/CreateDeploymentMessage.ts`
- `apis/deployments/RegenerateOneBotSetupMessage.ts`
- `apis/deployments/DeleteDeploymentMessage.ts`
- `pages/deployment/hooks/useDeploymentPage.ts`
- `pages/deployment/components/DeploymentList.tsx`
- `pages/deployment/components/SnowLumaSetupPanel.tsx`

讲解重点：组件负责展示和触发动作；页面 hook 保存核心交互状态；SnowLuma JSON 由纯函数生成；网络请求仍集中在 API class。

## 当前验证边界

- Scala 编译通过。
- TypeScript 严格类型检查通过。
- 新增公开 API 数量：2。
- 新增数据库表数量：0。
- 没有在 Windows 上运行真实 SnowLuma/QQ 联调。
- 没有声称 QQ 已经成功上线。

## Code Review 时值得问的五个问题

1. 为什么 `ConnectorAccessToken` 与 `ConnectorTokenHash` 必须是两个类型？
2. 为什么群消息应在调用模型之前停止？
3. 为什么重新生成 token 后还要对每条 WebSocket 消息重新验证？
4. 为什么删除部署不删除 Bot 和历史对话？
5. 为什么 SnowLuma 配置 JSON 放在前端纯函数，而 token 生成必须在后端？
