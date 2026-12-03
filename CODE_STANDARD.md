# AnonBot 写代码标准

适用范围：`qq-bot-digital-member-class-design` 的后续前端、后端与数据库改动。把本文件交给 AI 时，同时提供需求和仓库；AI 必须先读现有代码、`build.sbt`、`frontend/package.json`、课程 `rules.txt`，再修改。本文是执行清单，不代表现有代码的每一处都已符合清单。

## 1. 来源与优先顺序

| 来源 | 本项目采用的要求 |
| --- | --- |
| 用户的实际需求 | 决定功能范围、交互和优先级；不凭示例添加学生管理等无关业务。 |
| 课程课件 `lec2`–`lec5` | 先建模再实现；用类型表达领域；纯函数与副作用分离；React 由状态驱动展示。 |
| `rules.txt` | 对对象、消息 API、Table、Routes、前端目录和状态的具体约束。 |
| 当前仓库 | 保持已确定的命名、类型、依赖、目录和 API 契约；改动时说明与原规则示例路径的差异。 |

若规则示例写 `services/<service>/`，本项目现有等价布局为 `backend/src/main/scala/qqbot/microservices/<service>/`，共享技术代码在 `qqbot/infrastructure/`。新增业务代码继续按现有布局归属；不要为了字面匹配示例搬动整个仓库。这是**当前项目的结构决定**，不是把原规则改写成另一个要求。

## 2. 技术栈与主请求链路

- 后端：Scala 3、Cats Effect `IO`、Circe、PostgreSQL、sbt。前端：React、TypeScript、Vite、Tailwind；确有跨页面核心状态才用 Zustand。优先沿用当前依赖与版本。
- 请求路径：React 组件 → 前端 `XxxMessage.send()` → HTTP/JSON → 后端服务 `XxxRoutes` → 认证并取得可信 `UserId` → `XxxMessage.plan(connection): IO[Response]` → 公开 Table 方法 / 纯函数 / 其他消息 → 数据库 → JSON 响应 → React 状态更新。
- 网络、文件、数据库、时间与随机数等副作用留在明确的 `IO`、API、Table 或基础设施边界；纯函数仅由输入决定结果。

## 3. 强类型与类定义

1. **先列类型，再写 API 和页面。** 为 Bot、模板、技能、部署、会话、发布草稿等实体定义明确对象；为不同实体定义不同 ID，如 `BotId` 与 `DeploymentId`，即使底层都是 `Long` 也不能互换。
2. 用带校验构造入口的值类型表达有业务约束的数据，如 `BotName`、`QzonePostContent`、`OneBotUserId`。原始 `String`/`Int` 只在 JSON、数据库、外部协议和确实没有领域约束的文本边界使用。所谓“脏”是让未经校验的基本类型在业务流程中到处传递、解析和拼接，并非禁止所有 `String`。
3. 领域记录与复合值优先 `final case class`；有限状态用 `enum`，在 `match` 中穷尽处理；可能缺失用 `Option[T]`，可能失败的计算可用 `Try[T]`，可恢复业务错误用显式错误类型。优先 `val`、不可变集合与 `map`/`flatMap`；不以 `try/catch/finally` 组织主要业务流程。
4. `class` 生成实例，`object` 是单例，两者不等同；`trait` 定义能力或协议。伴生 `object` 放编解码器，独立 `object` 可作表模块或共享入口；不要为形式增加抽象类、接口和包装层。每个有明确意义的对象一个文件，同名伴生对象同文件，导入放文件顶部。
5. `objects/` 只放领域数据、枚举、值类型和必要编解码器。不要把 SQL、权限检查、随机 ID、远程调用、行映射或长业务流程塞进实体。API 专用请求/响应放 `objects/apiTypes/`；多字段响应使用独立 `final case class`。
6. Circe `Encoder`/`Decoder`、枚举字符串转换及特殊类型 codec 必须真正可用。输入非法时给明确错误，不用空字符串、`0`、`null` 或魔法状态冒充缺失值。

评审时应能回答：每个类表示什么、为什么需要独立类型、哪些值可不存在、哪些状态互斥、谁可以构造它，以及它与其他类的关系。

## 4. 后端服务、API 与 Routes

- 一个业务领域一个 `microservices/<service>/`；内部按需使用 `api/`、`objects/`、`routes/`、`tables/`、`utils/`。简单功能保持扁平。共享连接、模型客户端、事务和启动逻辑留在 `infrastructure/`。不为“微服务”这个名字增加无用部署、表或 API。
- 一个操作一个 `XxxMessage.scala`，请求字段放构造参数，继承 `APIMessage[Response]`；公共执行入口是 `plan(connection: Connection): IO[Response]`。无业务输入用 `NoRequestMessage[Response]`，不造空请求类；有令牌的消息按现有抽象处理，不机械增设子类。`plan` 应看得出所有权检查、业务步骤、副作用和失败处理的顺序。
- API 可调用其他公开消息的 `.plan(connection)`，也可调用任意服务公开且封装好的 Table `def`；不能访问别的服务私有 SQL 或 utils。本服务的辅助函数应使用 `private[服务名] def`，只在复用或缩短过长流程时提取。不要加入只做 `APIMessage → Service → Table` 转发的层。
- 一个服务集中注册自己的 `XxxRoutes`；全局路由组合服务路由。Routes 仅处理名称、JSON 解码、会话令牌验证、构造消息、调用和编码，不写业务规则。路由名由 `Message` 类名按前后端一致的函数推导，不各处手写。
- 前端传来的 token、用户 ID、QQ 号与目标归属都未经信任。路由先把 token 解析成可信 `UserId`，消息再检查当前用户对 Bot、草稿、部署或目标资源的权限。不能以“查到了记录”代替授权。
- 多次相关写入明确使用事务；失败不能留下半完成状态。外部模型、SnowLuma、QQ 与文件系统副作用不能假装能随 PostgreSQL 回滚：明确写入顺序、重试和幂等边界。

## 5. PostgreSQL 与 Table

- 每张表一个 `tables/XxxTable/` 文件夹，含 `XxxTable.scala` 和 `XxxTableInitializer.scala`。Initializer 负责建表、索引、外键和约束；总初始化器只按依赖顺序调用各表初始化方法。
- Table 中每个 SQL 用相邻的 `private val ...Sql` 和语义明确的公开 `def` 配对；公开方法返回 `IO[T]`，封装参数绑定、执行与行映射。不暴露 SQL 字符串或“传任意 SQL 执行”的接口。复杂业务判断留在消息中。
- 每行有主键；关联用外键；唯一性、非空、状态范围和常用查询索引按真实需求设置。时间、数字、布尔列使用数据库原生类型；复杂数据选择关系表、数组或 JSONB，并说明查询方式，不默认全部转成文本。
- 新增表或 API 前先检查能否复用现有模型与公开方法；控制类、表、路由数量。删改字段时同时检查迁移、旧数据、后端 codec 与前端类型。

## 6. React、状态和页面

- 区分**常量**、可变化的**核心状态**和由核心状态纯计算的**派生数据**。派生数据优先在渲染时计算或用纯函数，不另存一份，也不用 `useEffect` 同步普通计算结果。
- 页面级 hooks 协调请求与交互；`functions/` 只放显式输入/输出的纯函数；组件负责展示与调用动作。复杂页面的 `index.tsx` 保留可见业务骨架；专用组件、hooks、类型和函数放页面附近，通用 UI 才放 `components/ui/`。
- 只有真正跨页面共享的核心状态进入 Zustand；store 的内部实现尽量私有，向外提供语义清楚的 `useXXX()` 订阅、`setXXX()` 更新和 `getXXXSnap()` 快照入口。组件用订阅 hook 读取，快照读取只用于非 React 边界。复杂异步页面明确区分 loading、ready、empty、error、submitting 等状态；简单表单不强行套大型状态机。
- 前端 `src/apis/<service>/XxxMessage.ts` 对应每个面向前端的后端消息，声明输入与 `Promise<Response>`。通用发送、认证、名称推导和错误处理集中在 `apis/shared/`。前端不得自报可信 `UserId`；身份差异由后端认证边界解释。
- 使用 Tailwind 和现有 UI/美术资源；必要时才写独立 CSS。修布局时检查窄屏、宽屏、缩放、滚动和键盘操作。不要因改样式破坏现有交互或删除仍被引用的资源。

## 7. 外部平台、秘密与内容发布

- DeepSeek Key、数据库密码、QQ 登录材料、SnowLuma token 和浏览器 Cookie 不写进源码、测试样例、截图、日志或作业包。配置状态可以显示，明文不回显。读取平台保存 Key 时按当前用户隔离；环境变量仅按当前约定回退。
- SnowLuma、B站、小黑盒等外部工具的能力要区分“代码已有接口”“本地服务已连接”“真实平台行为已观察”。不能以端口可达或编译通过声称 QQ 私聊、评论、@ 通知已成功。
- 生成内容、保存草稿、逐条审批和实际发送是不同状态。未经用户明确确认，不自动公开评论或发布 QQ 空间；失败或结果不明时先核对远端，避免重复发送。

## 8. 每次开发的完成标准

1. 先读受影响的类型、消息、表、Routes、前端 API 和页面，列出将改的领域对象及前后端字段；不从示例业务反推真实需求。
2. 实现后核对：消息名、请求/响应字段、枚举值、时间格式、可空语义、权限和错误码在两端一致。内部消息无需前端文件。
3. 执行与改动相关的编译、TypeScript 检查和有意义的测试；需验证完整静态契约时运行 `node scripts/verify-static.mjs`。不要把未跑过的 Windows、DeepSeek 或 QQ 实测写成通过。
4. 交付时说明：改动文件与原因、类/表/API 数量是否新增及理由、实际运行的检查与结果、未验证的外部依赖、下一步人工测试。文档放源码目录之外。

## 可直接交给 AI 的指令

> 请先阅读本文件、仓库现有代码、课程 `rules.txt` 和我的具体需求。先列出需要新增或修改的领域类型、API、Table、Routes、前端 API 类及页面状态，并说明为什么每一个都有必要。保持当前仓库架构，按上述边界实现；每个新功能同时核对前后端类型与请求响应。完成后只报告实际跑过的检查，列出外部平台尚未验证的部分。不要增加无关功能，不要把未经确认的内容自动发布。
