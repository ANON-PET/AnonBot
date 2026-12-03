# 第二阶段：技能后端完整链路讲解

## 1. 本次补了什么

技能服务原来只有类型和未实现的 Message。本次补齐：

```text
AddBotSkillRequest / SetBotSkillEnabledRequest
  -> SkillsRoutes
  -> token 解析为可信 UserId
  -> AddBotSkillMessage / SetBotSkillEnabledMessage
  -> BotProfileTable 检查 Bot 与所有者
  -> BotSkillTable 执行持久化
  -> AddBotSkillResponse / SetBotSkillEnabledResponse
```

实现范围是“配置技能”，不是“运行技能”。问答、提醒、投票等技能如何实际执行，仍属于后续阶段。

## 2. Table 与 TableInitializer

`BotSkillTableInitializer` 维护 `bot_skills` 表：

- `id` 是主键。
- `bot_id` 外键引用 `bots(id)`，删除 Bot 时级联删除技能。
- `skill_type` 用 CHECK 限制为五种 `SkillType`。
- `(bot_id, name)` 唯一，防止同一 Bot 出现同名技能。
- 名称和指令同时在值类型与数据库 CHECK 中限制长度。
- `bot_id` 有索引，便于列出某个 Bot 的技能。

`BotSkillTable` 公开五个含义明确的方法：

- `insert`
- `findById`
- `findByBotIdAndName`
- `listByBotId`
- `updateEnabled`

每个方法只接收领域类型并返回 `IO[T]`。SQL、JDBC 参数绑定和 `ResultSet` 行映射都是 Table 私有实现。

## 3. AddBotSkillMessage 的业务顺序

`plan(connection)` 显式展示以下步骤：

1. 使用 `BotProfileTable.findById` 查找 Bot。
2. 比较 `bot.ownerId` 与路由传入的 `trustedUserId`。
3. 使用 `BotSkillTable.findByBotIdAndName` 检查重复技能。
4. 调用 `BotSkillTable.insert`。
5. 包装为唯一返回类型 `AddBotSkillResponse`。

权限判断没有放进 Route，也没有放进 Table。Route 不知道“谁可以添加技能”，Table 也不负责业务授权；这个规则属于 API Message 的业务计划。

## 4. SetBotSkillEnabledMessage 的业务顺序

1. 按 `BotSkillId` 查找技能。
2. 根据技能的 `botId` 查找 Bot。
3. 确认可信用户是 Bot 所有者。
4. 调用 `BotSkillTable.updateEnabled`。
5. 返回 `SetBotSkillEnabledResponse`。

这段代码特意没有相信前端提交的 `userId` 或 `botId`。技能实际属于哪个 Bot，必须从数据库中的技能记录取得。

## 5. token 与可信身份

外部 Route Request 只有技能操作所需的字段：

```scala
final case class AddBotSkillRequest(
  botId: BotId,
  name: SkillName,
  skillType: SkillType,
  instructions: SkillInstructions
)
```

内部 Message 多一个 `trustedUserId`：

```scala
final case class AddBotSkillMessage(
  trustedUserId: UserId,
  botId: BotId,
  name: SkillName,
  skillType: SkillType,
  instructions: SkillInstructions
)
```

这个 ID 不是前端填写的。`AuthenticatedRoute` 把原始 token 转为 `UserToken`，调用 `ResolveTokenMessage.plan`，查找尚未过期的 session，得到可信 `UserId` 后才构造内部 Message。

## 6. 为什么这不算“脏操作”

- 数据库副作用放在 `IO.blocking` 中，没有伪装成纯函数。
- 业务顺序通过 `for` 推导式组合 `IO`，没有在对象构造时偷偷访问数据库。
- 名称、指令、ID 和技能类型都有不同的领域类型。
- SQL 没有离开所属 Table。
- Route 只做解码、认证、构造 Message 和编码响应。
- `Option` 表达缺失，`enum` 表达有限状态，没有用魔法字符串表达业务状态。
- 数据库行到领域值的恢复属于 Table 私有映射，领域对象没有数据库专用构造方法。

这里的数据库读写本身当然是副作用。所谓“干净”不是假装没有副作用，而是让副作用只出现在明确的 `IO` 和 Table 边界中。

## 7. 向老师讲的一分钟版本

> 我给技能服务补了一条完整后端链路。外部请求不包含可信 userId，SkillsRoutes 先让公共认证边界把 token 解析成可信 UserId，再构造 AddBotSkillMessage。plan 先通过公开的 BotProfileTable 方法检查 Bot 是否存在和当前用户是否拥有它，再检查同名技能，最后调用 BotSkillTable.insert。BotSkillTable 只负责 SQL、参数绑定和行映射，权限规则留在 Message。数据库用外键、唯一约束和 CHECK，Scala 侧用 BotId、SkillName、SkillType、SkillInstructions，因此边界字符串不会在业务内部混用。
