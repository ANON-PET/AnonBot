# 前后端代码规范与规模审查

审查日期：2026-11-01

审查依据：`前后端系统设计知识要点与AI实现规范.md`。其中学生业务和目录名称只视为示例，QQ 群数字成员工坊的真实需求与现有目录决定实际服务划分。

## 1. 总体结论

项目符合规范中的主请求路径：

```text
React component
  -> page hook
  -> frontend XxxMessage.send()
  -> HTTP / JSON
  -> backend service Routes
  -> token -> trusted UserId
  -> XxxMessage.plan(connection): IO[Response]
  -> public Table def
  -> PostgreSQL
```

没有发现无意义的转发 Service 层、空 Message、前端伪造可信用户 ID、组件直接 fetch、纯函数读取 store，或者 Table 暴露任意 SQL 执行入口。

## 2. 当前规模是否合理

| 项目 | 数量 | 审查结论 |
| --- | ---: | --- |
| 业务微服务 | 6 | 合理；每个服务有独立数据或业务职责 |
| PostgreSQL 表 | 9 | 合理；新增模型生成状态表支持幂等、失败和重试 |
| 后端 Message | 15 | 合理；14 个公开操作，1 个内部 token 解析 |
| 前端业务 API Message | 14 | 与 14 个公开后端路由一一对应 |
| React 页面 | 10 | 符合作业约十页的要求 |
| Scala `final case class` | 106 | 新增模型、生成状态和请求幂等强类型；均有明确职责 |
| Scala enum | 14 | 均表达真实有限状态 |

106 个 case class 不能直接理解为 106 个业务实体。它包含领域实体、强类型 ID、密码/模型材料、字符串值类型、API Message、外部 Request、Response、运行配置和路由辅助类型。当前没有为了形式而存在的抽象父类，也没有只有转发作用的 Service 类。

## 3. 数据库审查

| 表 | 所属服务 | 存储职责 |
| --- | --- | --- |
| `user_accounts` | accounts | 创建者账户 |
| `user_sessions` | accounts | token hash 与过期时间 |
| `bot_templates` | templates | 系统模板与默认人设 |
| `bots` | bots | 用户 Bot、人设和状态 |
| `bot_skills` | skills | Bot 的可启停技能 |
| `bot_deployments` | deployments | 平台绑定和部署状态 |
| `conversations` | conversations | 一次对话及其渠道 |
| `chat_messages` | conversations | 对话中的消息 |

每张表都有独立主键；跨实体关系使用外键；一对多查询列有索引；用户名、Bot 名称、技能名称和平台绑定具有对应唯一约束；枚举列使用 CHECK 约束。

本次补齐了三处数据库与领域规则的差距：

- `bots`：人设字段最大长度与 Scala 值类型一致。
- `bot_templates`：名称、描述和默认人设长度与领域类型一致。
- `bot_deployments`：Web Sandbox 必须没有 external Bot ID，QQ 平台必须提供 external Bot ID。

这些约束由幂等的 PostgreSQL 初始化语句添加，已有数据库和新数据库都会执行检查。

## 4. 对象与类型审查

- 业务实体使用 `final case class`，没有可变字段。
- ID 类型彼此区分，例如 `UserId`、`BotId`、`ConversationId`。
- 字符串业务值通过私有构造与 `fromString` 校验，例如 `BotName`、`SkillInstructions`、`ExternalBotId`。
- 有限状态使用 enum，并在伴生 object 中集中处理字符串转换和 Circe codec。
- 复合对象只组合领域字段，不包含 SQL、权限判断或网络调用。
- `Option[T]` 用于可缺失值；Table 的按 ID 查询返回 `IO[Option[T]]`。

本次让 8 个 ID 的 JSON Decoder 拒绝零和负数。数据库生成的 ID 仍然编码为普通 JSON 数字，因此前端协议没有改变。

## 5. API 与路由审查

公开 API 数量为 14 个。每个公开后端 Message 都有一个同名的前端 API class；类名去掉 `Message` 后小写，前后端得到相同路由名。

公开且无需 token 的 API 只有 `registeruser`、`loginuser` 和 `listbottemplates`。其余 10 个 API 都要求 Bearer token。认证 Route 先解析 token 得到可信 `UserId`，再构造内部 Message。前端请求体不包含 `trustedUserId`，这是安全边界的有意差异，不是前后端不对齐。

所有 14 个前端业务 Message 均被页面实际使用，没有孤立 API。`GetBotDetailMessage` 被多个页面复用，没有为了每个页面复制一条详情接口。

## 6. 前后端契约对齐

已经核对请求字段名称与可空性、Response 外层字段、ID 的数字编码、值类型的字符串编码、Option 对应 `null`、List 对应数组、Timestamp 对应 ISO-8601 字符串、7 组业务枚举与 API 错误码。

```text
前端业务 Message：14
后端公开 Route：14
仅存在于前端：0
仅存在于后端：0
```

## 7. 前端规范审查

- 页面组件不直接 fetch；网络副作用集中在 `apis/shared/sendAPI.ts`。
- API class 按后端服务分类，提供 `send(): Promise<Response>`。
- token 与当前用户是唯一的跨页面 Zustand 状态；store 本体保持私有。
- 页面核心状态位于 hook；派生数据由纯函数计算。
- 复杂页面的 `index.tsx` 只保留高层结构。
- 提交状态与加载状态使用可辨识联合类型。

本次增强统一发送边界：网络不可达、空响应、非 JSON 响应会得到统一 APIError；认证请求返回 401 时会清理失效会话。

## 8. 验证结果

- Scala 3 编译通过。
- TypeScript 严格检查通过。
- Vite 生产构建通过。
- PostgreSQL 初始化成功，三条新增约束真实存在。
- 使用合法 token 请求 `botId = 0`，得到 HTTP 400 与 `validation` 错误。
- API 和表数量没有因本次优化增加。

## 9. 保留的合理限制

- TypeScript 目前信任后端成功响应的 JSON 形状，没有增加运行时 schema 库；课程项目中可以接受。
- Scala Long 的理论范围大于 JavaScript 安全整数范围；当前自增 ID 规模不会触发该问题。
- API 路由名依赖 Message 类名，因此 Vite 构建关闭类名压缩。若以后改变压缩配置，必须重新验证 14 个路由名。
- QQ 与模型适配器尚未实现；Pending 部署记录不能表述为真实上线。
