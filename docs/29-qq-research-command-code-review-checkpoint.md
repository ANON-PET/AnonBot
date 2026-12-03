# QQ 资料命令 Code Review 检查点

更新日期：2026-11-05

## 本轮完成

SnowLuma OneBot 私聊现在可以识别一个明确的只读资料命令：

```text
/research
https://www.bilibili.com/video/...
标题
用户实际看到的简介、字幕或正文
```

也支持中文命令 `/资料`。命令经过 `ResearchCommand` 解析后复用现有 `CreateResearchDigestMessage`，不会复制模型调用和数据库写入逻辑。生成结果保存为同一种 `ResearchItem`，并通过 `send_private_msg` 返回 QQ。

## 身份边界

`externalBotId` 表示 SnowLuma 登录的 QQ；`authorizedRequesterId` 表示允许下达资料任务的 QQ。两者语义不同，不能复用同一个字符串字段。

创建 OneBot 部署时必须提供授权操作 QQ。收到资料命令后：

1. WebSocket 已先验证连接 token 与 SnowLuma `X-Self-ID`。
2. `HandleOneBotEventMessage` 再比较消息发送者与 `authorizedRequesterId`。
3. 只有匹配时才调用模型并写入创建者资料库。
4. 不匹配时返回权限提示，不保存资料。

旧部署的新增字段为空，因此不能执行资料命令；删除并重新创建部署即可绑定操作 QQ。普通私聊仍走原 Bot 对话，群聊仍不处理。

## 类型与数据变化

- `OneBotUserId` 新增 Circe 数字编解码，仍只能通过正数校验构造。
- `BotDeployment` 新增 `Option[OneBotUserId]`，而不是裸 `String`。
- `CreateDeploymentRequest/Message` 前后端同步增加授权操作 QQ。
- `bot_deployments` 增加可空 `authorized_requester_id BIGINT`，并带正数约束。
- 没有新增 API、数据库表或前端页面。

## 建议 Code Review 顺序

1. `research/objects/ResearchCommand.scala`
2. `deployments/objects/onebot/OneBotUserId.scala`
3. `deployments/objects/BotDeployment.scala`
4. `deployments/api/CreateDeploymentMessage.scala`
5. `deployments/api/HandleOneBotEventMessage.scala`
6. `BotDeploymentTable.scala` 与 initializer
7. 前端 `CreateDeploymentForm.tsx` 和 `useDeploymentPage.ts`

本轮停止在“QQ 私聊命令 → 授权 → 复用摘要 API → 保存 → QQ 回复”的边界。尚未实现平台自动搜索或浏览器提取，也没有加入任何平台账号写操作。
