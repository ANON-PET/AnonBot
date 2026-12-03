# 前端结构与复杂度审查

## 1. 为什么 6 个微服务合理

- `accounts` 拥有用户和登录会话。
- `templates` 拥有系统提供的 Bot 模板。
- `bots` 拥有用户创建的 Bot 与人设。
- `skills` 拥有可启停的技能配置。
- `deployments` 拥有 Bot 与外部聊天平台的绑定配置。
- `conversations` 拥有会话、消息和统计查询。

再合并会让表和职责混杂；继续拆分则会出现只有一两个转发类的空微服务。因此当前粒度适合课程项目。

## 2. 为什么 9 张表合理

每张表都对应一个需要独立生命周期或一对多关系的实体。`UserSession` 不能塞入用户表，因为一个用户可以有多个 token；技能、部署、会话和消息也都是一对多。当前没有为缓存、审计、事件、Outbox、文件等尚不存在的能力建表。

## 3. 类数量如何控制

“类多”本身不是问题，关键是每个类是否消除了一种歧义：

- `UserId` 与 `BotId` 防止 ID 误传。
- `BotName` 与 `SystemPrompt` 让校验集中在构造边界。
- enum 关闭非法状态集合。
- Request、Message、Response 分开，表达外部输入、可信内部命令和返回协议。

已删除没有真实 `plan` 的占位 Message 和 Response。ID 的 JSON 编码也从对象简化为数字。因此保留的类型主要服务编译期安全，而不会污染前端协议。

## 4. 前端目录与后端对应

```text
frontend/src/
  apis/
    shared/              APIMessage、发送、命名、认证和错误
    <service>/           一个公开 API 一个 Message 类，以及前端所需类型
  stores/                跨页面核心状态的私有 Zustand store
  pages/                 十个路由页面；复杂页面就近放 hooks/functions/components
  shared/                跨页面组件、hook 与格式化函数
  components/ui/         小型视觉组件
```

前端没有复制 Scala 的每一个值类型。浏览器表单输入在提交前仍是字符串或数字；真正的业务校验由后端 Decoder 和值类型完成。前端 TypeScript 主要表达响应结构、枚举联合类型和页面状态。

URL 与输入框是非可信边界。复用的纯函数只把字符串转换为合法正整数；转换失败以 `null` 表达，并由页面 hook 显式进入错误状态。这样既不为每个 ID 复制一套前端包装类，也不会把 `NaN` 或零值送进后端。

## 5. 状态管理

Zustand 只保存跨页面长期需要的 token 与当前用户。私有 store 不直接导出，外部只使用 `useSessionToken()`、`useCurrentUser()`、`setSession()`、`setCurrentUser()`、`clearSession()` 和 `getSessionTokenSnap()`。Bot 列表、详情和统计由页面 hook 读取，表单草稿留在页面局部状态。

## 6. API 约定

前端类名与后端 Message 对应，例如：

```text
CreateBotMessage.send() -> POST /api/createbot
GetBotDetailMessage.send() -> POST /api/getbotdetail
```

`APIMessage.send()` 委托 `sendAPI` 统一附加 JSON、Bearer token 与错误解析。公开 API 总数为 14；`LoginUserMessage` 解决重新登录，`SendSandboxMessageMessage` 负责唯一的模型发送闭环。页面可以复用同一 API，而不是为每个状态再创建接口。Vite 生产构建关闭类名压缩，确保根据 Message 类名推导的路由在构建后仍然稳定。
