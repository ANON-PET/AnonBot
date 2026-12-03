# 类型系统重构讲解稿

## 1. 当前目录为什么这样拆

项目采用参考图的顶层职责分离，同时保留课程对单个微服务内部结构的要求：

```text
qqbot/
  infrastructure/  API 契约、数据库初始化、共享路由机制
  microservices/   accounts、bots、templates、skills 等业务微服务
  routes/          全局 ApplicationRoutes
  shared/model/    BackendError、Timestamp 等真正共享模型
```

每个业务微服务内部保持统一：

```text
microservices/<service>/
  api/
  objects/
    apiTypes/
  routes/
  tables/
  utils/
```

`objects/` 已扁平化。ID、值类型、枚举和领域模型各自仍是一文件一类型，但不再为了分类增加四层子目录。只有 API 专用 Request/Response 保留 `apiTypes/`，因为它们与核心领域对象具有不同边界。

`tables/XxxTable/` 仍保留一层，因为原始规则明确要求每张表的 `XxxTable.scala` 与 `XxxTableInitializer.scala` 放在同一独立文件夹中。

## 2. 老师说“操作字符串很脏”是什么意思

问题不是 JVM 里出现了 `String`，而是所有概念都暴露成相同类型：

```scala
def createBot(name: String, avatarUrl: String): Unit
```

这段代码允许调用者把网址传到名字位置，也允许空名称一直流入数据库。编译器无法帮助发现错误，校验逻辑还会散落在路由、Message 和 Table 中。这种设计通常称为 `stringly typed` 或“基本类型偏执”。

重构后：

```scala
def createBot(name: BotName, avatarUrl: Option[AvatarUrl]): Unit
```

此时：

- `BotName` 和 `AvatarUrl` 不能误传。
- `BotName.fromString` 集中完成去空格和 1～80 字符校验。
- 无头像使用 `None`，不再用空字符串作为暗号。
- JSON 和数据库读取负责完成一次“字符串到领域值”的转换。
- 进入业务流程后，代码只操作已经合法的领域类型。

## 3. 四种类型各自怎么讲

### ID 类型

`UserId` 与 `BotId` 底层都是 `Long`，但代表不同实体。独立类型让编译器阻止 ID 误传。

### 值类型

`BotName`、`Username`、`MessageContent` 等仍可能用字符串保存数据，但构造函数私有，只能通过伴生对象校验后创建。值类型回答“这个字符串是什么、满足什么规则”。

`Timestamp` 更进一步：内部直接保存 `java.time.Instant`，而不是保存未经验证的时间字符串。只有 JSON 边界把 ISO-8601 文本转换为 `Instant`，数据库边界也直接读写时间对象，因此业务代码不会解析或拼接时间字符串。

### enum

`BotStatus`、`UserRole` 等只有固定选项。使用 `enum` 后，代码不能随意制造 `"almost_running"` 之类的非法状态。

### 领域模型

`BotProfile` 不负责重新校验所有文本，而是组合已经有含义的 `BotId`、`BotName`、`BotPersona`、`BotStatus`。模型回答“一个完整 Bot 由什么组成”。

## 4. 以创建 Bot 为例讲完整边界

```text
前端 JSON 字符串
  -> Circe Decoder
  -> BotName / Option[AvatarUrl]
  -> CreateBotRequest
  -> 路由注入可信 UserId
  -> CreateBotMessage.plan
  -> BotProfileTable
  -> JDBC 边界取 .value 写入数据库
```

反方向从数据库读取时，Table 的私有行映射使用值类型统一的 `fromString` 恢复领域值。如果数据库里已有不满足当前规则的脏数据，它会在 Table 边界立刻失败，而不是把错误继续扩散到业务层。领域对象本身不包含数据库专用构造方法。

## 5. 为什么仍有一些 String

不应机械地给每个字符串都包一层类型。以下内容继续保留 `String` 是有意的：

- SQL 语句：只在 Table 内部存在的技术文本。
- 错误详情：用于向调用者解释失败原因。
- API 路由名称：系统分发使用的技术标识。
- `fromString` 的原始参数：它正是边界转换的输入。
- 时间的 JSON 表示：只在 Encoder/Decoder 边界转换，领域内部保存 `Instant`。

判断标准不是“有没有 String”，而是“业务核心是否会把不同含义的 String 混在一起操作”。

## 6. 两分钟课堂讲法

> 我先在顶层分开 infrastructure、microservices、routes 和 shared，再在每个业务微服务中保留 api、objects、routes、tables、utils。objects 是扁平的，但每个概念仍有独立类型：ID 类型防止实体标识误传，enum 限制状态集合，值类型集中保存文本含义和校验规则。以创建 Bot 为例，外部 JSON 中的字符串会在 Decoder 边界转换成 BotName 和 AvatarUrl，路由再注入由 token 得到的可信 UserId，CreateBotMessage 只接收已经合法的领域类型，Table 最后在 JDBC 边界取 value 写库。因此 String 没有消失，但它被限制在输入、数据库和错误说明这些边界。
