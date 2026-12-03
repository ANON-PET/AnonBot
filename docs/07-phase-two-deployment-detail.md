# 第二阶段：部署记录与 Bot 详情聚合

## 1. 为什么只实现创建记录

当前项目没有 QQ Official Bot 或 OneBot 的网络适配器，因此本阶段只创建状态为 `Pending` 的部署记录，不把它直接写成 `Running`。

项目没有提前定义 `StartDeploymentMessage` 和 `StopDeploymentMessage`。只有后续能实际调用外部平台、处理成功与失败并保存错误信息时，才同时增加类型、路由和状态转换，避免产生没有行为的类。

## 2. 部署表

`bot_deployments` 包含：

- `bot_id`：引用所属 Bot。
- `platform`：封闭的 `ChatPlatform`。
- `external_bot_id`：QQ 或 OneBot 平台的外部标识，Web 沙盒不使用。
- `status`：封闭的 `DeploymentStatus`。
- `last_error`：最近一次外部部署错误。
- `created_at`、`updated_at`：创建与更新时间。

数据库负责外键、平台 CHECK、状态 CHECK、长度约束、唯一约束和索引。Scala 使用 `BotId`、`ExternalBotId`、`ChatPlatform` 与 `DeploymentStatus` 表达同一组规则。

## 3. 创建部署的 plan

`CreateDeploymentMessage.plan` 的步骤是：

1. 查找 Bot。
2. 检查可信用户是否为 Bot 所有者。
3. 拒绝仍处于 `Draft` 的 Bot。
4. 用纯函数检查平台与 `ExternalBotId` 的组合。
5. 检查同一 Bot 是否已有相同平台的部署记录。
6. 检查外部 Bot ID 是否已经绑定到其他部署。
7. 插入 `Pending` 部署并返回 `CreateDeploymentResponse`。

平台规则采用完整模式匹配：

- `WebSandbox` 必须没有外部 Bot ID。
- `QQOfficialBot` 必须有外部 Bot ID。
- `OneBotV11` 必须有外部 Bot ID。

如果以后增加平台，模式匹配会提示开发者补充规则，而不是静默落入宽泛的字符串分支。

## 4. Bot 详情聚合

`GetBotDetailMessage` 归属于 bots 服务，但可以按课程规则调用其他服务公开 Table 方法：

```text
BotProfileTable.findById
  -> 检查 ownerId
  -> BotSkillTable.listByBotId
  -> BotDeploymentTable.listByBotId
  -> GetBotDetailResponse
```

它没有访问技能或部署服务的私有 SQL，也没有增加只做转发的 Service 层。三个查询使用同一个事务连接顺序执行，避免在单个 JDBC Connection 上并发查询。

## 5. 信任边界

外部 `GetBotDetailRequest` 只有 `botId`。内部 `GetBotDetailMessage` 才有 `trustedUserId`，这个 ID 由 `AuthenticatedRoute` 根据 token 注入。

外部 `CreateDeploymentRequest` 同样没有 `userId`。因此前端无法通过修改 JSON 来冒充另一个 Bot 的所有者。

## 6. 向老师讲的一分钟版本

> 我把部署分成“数据库中的部署配置”和“真实外部平台启动”两件事。目前实现前者：CreateDeploymentMessage 检查可信用户、Bot 状态、平台参数和重复记录，再创建 Pending 部署。Running 状态没有在缺少 QQ 适配器时伪造。Bot 详情则通过一个 Message 调用三个服务公开的 Table 方法，组合 Bot、技能和部署。SQL 仍由各自服务维护，跨服务只使用公开 def，整个聚合过程在同一个事务连接中按顺序执行。
