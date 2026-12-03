# AnonBot 类型定义与 object 编码指南

用途：以后为本项目新增或修改功能时，先按这份指南设计类型，再写 API、表和页面。它是**写代码的规则**，不是现有代码的合规审计。通用规则另见同目录的 `CODE_STANDARD.md`；本文件专门解释强类型、类与 `object`。

依据：课程 `lec2`–`lec5`、`rules.txt` 第 13–30 条、原《前后端系统设计知识要点与AI实现规范.md》，以及本项目现有命名。下面的具体 Bot 示例属于**项目应用**，不是课件里的固定业务。

## 1. 写一个功能前，先列出六类类型

| 需要回答的问题 | 应选择的类型 | 本项目示例 |
| --- | --- | --- |
| 这是谁的标识？ | 独立 ID 值类型 | `BotId`、`UserId`、`BotTemplateId` |
| 这个文本或数字有约束吗？ | 有校验入口的值类型 | `BotName`、`TemplateName` |
| 这是一条由多个字段组成的记录吗？ | `final case class` | `BotProfile`、`BotPersona` |
| 这个状态只有有限种吗？ | `enum` | `BotStatus`、`UserRole` |
| 这是一次操作及其输入吗？ | `final case class XxxMessage` | `CreateBotMessage` |
| 这只是某个接口的输入或输出形状吗？ | `objects/apiTypes/` 中的类型 | `CreateBotResponse` |

不要因为字段叫“名称”就一律新建类型，也不要因为底层可以用 `String` 就一律传裸字符串。创建类型的理由应是：**防止混用、限制非法值、表达业务概念，或固定有限状态**。每增加一个类型都要能说出它挡住了什么错误。

## 2. 强类型具体体现在哪里

**不同概念不能互换。** `BotId` 与 `UserId` 底层都是 `Long`，但后端 API 应分别要求对应类型。把用户 ID 传给需要 Bot ID 的方法，应在编译期暴露问题。

**非法值不能轻易构造。** `BotName` 以私有构造器和 `fromString` 统一处理空白、长度等约束；`BotId.fromLong` 拒绝非正数。JSON 解码器应复用这些入口，不能另开一条绕过校验的路径。

**不存在与失败要明说。** 模板可不选用 `Option[BotTemplateId]`，查询不到不能用 `BotId(0)` 或空字符串代替。输入不合法可返回 `Either[错误, 值]`，可恢复业务失败用明确错误，数据库/网络副作用放进 `IO`。不要随意用 `null`、魔法数字或吞掉异常。

**有限状态要封闭。** `BotStatus` 只有 `Draft`、`Ready`、`Running`、`Stopped`、`Failed`；新增状态时，应检查每处 `match`、数据库表示、JSON 值和前端联合类型。

**记录字段本身也要有意义。** 例如现有 `BotProfile` 的 `id: BotId`、`ownerId: UserId`、`templateId: Option[BotTemplateId]`、`name: BotName`、`status: BotStatus`，比一排 `Long`/`String` 更容易检查。

## 3. Scala 的 class、case class、trait、enum、object

| 写法 | 含义 | 什么时候使用 |
| --- | --- | --- |
| `class` | 类，实例由构造产生 | 需要普通实例及其行为时；本项目领域数据通常优先 `final case class` |
| `final case class` | 不可继承的记录/复合值，默认按值比较 | 领域对象、值类型、API 消息、请求/响应 |
| `trait` | 能力或协议 | 如 `APIMessage[Response]` 规定 `plan` 接口 |
| `enum` | 一组封闭的取值 | 角色、状态、平台类别等 |
| `object` | 单例，不是 `class` 的一个实例 | 伴生编解码器与构造入口、Table、Routes、共享入口 |

`class` 与 `object` 是两种不同声明。同名的 `final case class BotId` 和 `object BotId` 是**伴生关系**：前者表示一个 Bot ID 值，后者集中管理如何从原始 `Long` 构造、如何编解码。不要把所有业务代码都堆进 `object`。

本项目已经采用的 ID 模式：

```scala
final case class BotId private (value: Long)

object BotId:
  def fromLong(value: Long): Either[String, BotId] =
    if value > 0 then Right(BotId(value))
    else Left("Bot ID must be positive")

  given Encoder[BotId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[BotId] = Decoder.decodeLong.emap(fromLong)
```

示例省略了置顶的 `package` 和 `import`；实际文件必须补全。关键点是：对外只有受控构造入口，解码复用同一校验，编码明确还原线上的数字。不要为“强类型”机械包装每个普通文本，也不要在业务中反复 `.value` 后用原始值做判断。

## 4. object 应该放什么、不该放什么

**同名伴生 object**：`fromString`/`fromLong`、必要的纯校验、`Encoder`/`Decoder`、枚举的 `toString`/`fromString`。如 `BotStatus` 的字符串形式统一由伴生 object 定义，非法值解码失败。

**Table object**：一张表的私有 SQL 和公开 `IO[T]` 方法。SQL、参数绑定、行映射属于表层；建表、约束与索引放对应的 `TableInitializer`。

**Routes object**：注册公开消息，做 JSON 解码、身份转换、调用 `plan` 和响应编码；业务规则留给消息。

**不要放入领域 object**：数据库访问、随机生成 ID、权限判断、读取环境变量、模型调用、SnowLuma 调用、从 JDBC 行构造对象的逻辑、过长流程。这些工作应由 API、Table 或基础设施承担。

每个有独立意义的领域对象一个文件；同名伴生 object 与类型同文件。导入放顶部。只在确有共享行为时定义额外 object，不创建空壳或无意义转发层。

## 5. API 消息如何体现类型

`CreateBotMessage` 的后端输入是 `trustedUserId: UserId`、`templateId: Option[BotTemplateId]`、`name: BotName`、`avatarUrl: Option[AvatarUrl]`；返回 `IO[CreateBotResponse]`。这使操作者、可选模板、受校验名称、可选头像和响应类型一眼可见。

- 每个操作单独 `XxxMessage.scala`，使用 `final case class`，继承 `APIMessage[Response]`，以 `plan(connection: Connection): IO[Response]` 执行。
- 没有业务输入时用 `NoRequestMessage[Response]`，不造只为填空的请求类。
- API 专用传输类型放 `objects/apiTypes/`；多字段输出定义一个响应 `case class`，不返回含义不明的元组。
- 前端 token 是外部凭据。Routes 校验后得到可信 `UserId`，再构造内部消息；前端不可自报 `trustedUserId`。前后端字段在此边界允许有意不同。
- `plan` 清晰展示所有权检查、状态检查、读写与错误顺序；数据库、网络等副作用显式组合在 `IO` 中。纯计算抽成纯函数即可，不造只转发的 Service。

## 6. 前端的类型如何与后端对齐

后端强类型经过 JSON 后会变成 `number`、`string`、`null`、对象或数组。当前前端 `BotProfile.id: number`、`name: string`、`status: BotStatus` 属于**传输形状**；它与后端 JSON 对齐，但 `number` 本身还不能阻止把用户 ID 与 Bot ID 混用。不要宣称两端拥有同等强度的类型保护。

写新接口时逐项核对：字段名、JSON 类型、枚举字面值、可空性、时间格式、请求认证、响应与错误。后端 `Option[T]` 当前对应前端 `T | null` 时，应保持实际编码一致。前端状态使用字面量联合类型或可辨识联合类型表示封闭状态，禁止任意字符串冒充状态。

如果前端同类 ID 混用已经造成实际风险，可在 API 边界解析后使用 TypeScript 品牌类型及受控转换函数；要同步改调用点和校验。不要仅为了形式把所有 `number` 包成品牌类型，也不要以 TypeScript 断言代替运行时验证。后端值类型与前端类型各自负责其边界。

## 7. 每次写代码的顺序与检查清单

1. 写出本功能的领域名词、ID、受约束值、有限状态、记录、API 输入/输出；画清谁拥有谁、哪些字段可缺失。
2. 检查现有类型是否已有同一含义；无新概念就复用。新增类型时写明它阻止的混用或非法状态。
3. 定义 Scala 类型及伴生 object：受控构造、编解码、非法输入；定义 API 消息和需要的传输类型。
4. 定义表列与约束、公开 Table 方法、Routes 的令牌到可信身份转换；再实现前端 API 类型和页面状态。
5. 核对同一字段在 Scala、JSON、PostgreSQL 和 TypeScript 中的表示；特别检查 ID、枚举、`Option`/`null`、时间和错误。
6. 运行与改动相关的编译、TypeScript 检查和有意义的测试；只报告实际通过的项目。外部 QQ、DeepSeek、B站、小黑盒行为必须实测后才能称为已验证。

做 code review 时逐个类型问：**它表示什么？为何不是另一个现有类型？谁能构造它？非法值能进入吗？缺失与失败怎么表示？谁负责序列化？前端收到的实际 JSON 是否与声明一致？** 回答不了，就先调整类型设计，再扩展功能。
