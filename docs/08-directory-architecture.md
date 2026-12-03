# 后端目录架构说明

## 最终结构

```text
backend/src/main/scala/qqbot/
  infrastructure/
    api/
      APIMessage.scala
      NoRequestMessage.scala
    database/
      DatabaseInitializer.scala
      DatabasePool.scala
    config/
      ApplicationConfig.scala
      DatabaseConfig.scala
      ...
    http/
      HttpApiRoutes.scala
      ApiErrorCode.scala
      ApiErrorResponse.scala
    routing/
      APIMessageRouter.scala
      APIName.scala
      RegisteredRoute.scala
    server/
      Main.scala

  microservices/
    accounts/
      api/
      objects/
        apiTypes/
      routes/
      tables/
        UserAccountTable/
        UserSessionTable/
      utils/
    bots/
    templates/
    skills/
    deployments/
    conversations/

  routes/
    ApplicationRoutes.scala

  shared/
    model/
      BackendError.scala
      Timestamp.scala
```

## 各顶层目录的职责

### infrastructure

保存不属于某一个业务微服务的技术机制：公共 API 契约、请求路由、token 转换入口、事务边界、数据库连接池、运行配置、HTTP 边界和应用启动入口。

它不保存 Bot、技能或部署等业务对象。

### microservices

每个子目录都是一个明确的业务维护边界：

- `accounts`：用户、会话、token。
- `bots`：Bot 资料与人设。
- `templates`：Bot 模板。
- `skills`：Bot 技能配置。
- `deployments`：聊天平台部署记录。
- `conversations`：会话、消息表和统计查询。

每个微服务按真实需要使用 `api`、`objects`、`routes`、`tables` 和 `utils`。

### routes

只负责把各微服务公开的 Routes 合并成应用级路由列表。它不包含解码、认证或业务逻辑。

### shared

只保存无法合理归属于某一个业务微服务、又确实被多个模块共同使用的基础模型。当前只有 `BackendError` 和 `Timestamp`。

`UserId`、`BotId` 等类型没有移入 `shared/id`，因为它们分别由 accounts 和 bots 维护。跨服务直接引用公开类型不会改变其所有权。

## objects 为什么扁平

一个微服务的 `objects/` 通常只有少量到十几个领域类型。继续拆成 `ids`、`values`、`enums`、`models` 会让读者为了查看一个对象多展开四层目录，但没有形成新的业务边界。

因此现在采用一文件一类型的扁平结构：

```text
bots/objects/
  BotId.scala
  BotName.scala
  BotStatus.scala
  BotPersona.scala
  BotProfile.scala
  AvatarUrl.scala
  apiTypes/
```

类型的角色由清晰的名称和定义本身表达。只有 `apiTypes` 保留子目录，因为 Request/Response 是传输边界类型，不是核心领域对象。

## tables 为什么仍有独立文件夹

这是原始规则的明确要求：一张表的公开操作与初始化定义放在一起，便于同时找到。

```text
tables/
  BotProfileTable/
    BotProfileTable.scala
    BotProfileTableInitializer.scala
```

这层目录不是无意义嵌套，因为它把同一张表的两个文件组成一个明确模块。

## 没有创建的目录

参考图中还包含 `cache`、`events`、`outbox`、`realtime` 和 `storage`。当前项目没有这些真实能力，因此没有创建空目录。新增的 `config`、`http` 和 `server` 都对应已经存在的运行职责，不是空架构。
