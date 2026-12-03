# 参考代码对照与取舍

## 1. 采用的设计

用户提供的参考项目与当前项目具有相同的大方向：

```text
infrastructure/
microservices/
routes/
Main
```

本项目采纳并确认了以下做法：

- 技术基础设施与业务微服务分离。
- 每个业务微服务分别组织 API、objects、routes 和 tables。
- 每个微服务用一个 Routes 对象登记前端可调用 API。
- 顶层只组合各微服务 Routes。
- 前后端 API 文件按微服务和操作名称对应。
- build.sbt 显式指定 Main，运行时使用独立进程并提供日志实现。

## 2. 没有照搬的设计

参考项目中有一些做法不符合本项目课程规则或类型安全目标：

- 参考领域对象大量使用裸 `String` 表示用户 ID、用户名、密码、头像和各类业务 ID。本项目继续使用 `UserId`、`BotId`、`Username`、`AvatarUrl` 等独立类型。
- 参考 `UserAccount` 直接包含明文密码。本项目不在公开用户领域对象中保存或返回密码。
- 参考 API 在 `plan` 内部从全局 DatabaseSession 取得连接。本项目遵循课程要求，使用唯一入口 `plan(connection)`，事务由路由边界管理。
- 参考 TableInitializer 公开 SQL List，由大型 SchemaInitializer 汇总执行。本项目保持每个 SQL 私有，每个 TableInitializer 自己封装执行过程。
- 参考部分 Table 写方法返回 `Unit`，再由 API 手工包进 `IO.blocking`。本项目公开 Table 方法统一直接返回 `IO[T]`。
- 参考项目包含 Redis、Kafka、Outbox、MinIO 和实时通信。本项目当前没有相应需求，因此没有制造空目录或无用依赖。

## 3. 对课堂讲解的意义

可以向老师说明：参考代码用于确认模块边界和运行组织，但项目没有机械复制。每一个取舍都围绕课程规则：

1. 业务概念由类型表达，而不是依赖字符串约定。
2. `Message.plan(connection)` 明确展示业务步骤和副作用。
3. Table 封装 SQL 和 JDBC 细节。
4. Routes 只完成解码、可信身份转换和分发。
5. Main 只组装配置、连接池、初始化器和 HTTP 服务器。

因此目录看起来与参考项目属于同一种架构，但类定义和信任边界更加严格。

## 4. 实际运行验证

参考代码对照完成后，本项目在 PostgreSQL 17.11 上验证了：

- 9 张表自动初始化，包括独立的模型生成状态表。
- 健康检查返回 HTTP 200。
- 注册或登录产生新的原始 token，数据库只保存 token hash。
- token 可以转换为可信 `UserId`。
- 模板、Bot、人设、技能、Pending 部署、聚合详情和统计链路成功。
- 缺少 token、越权、未知 API、重复部署和非法请求分别返回正确错误状态。

验证结束时测试数据库包含 2 个用户、2 个 session、2 个模板、1 个 Bot、1 个技能和 1 个 Pending 部署。
