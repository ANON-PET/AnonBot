# 前端代码设计说明

## 1. 请求路径

```text
页面组件
  -> 页面 hook 中构造 XxxMessage
  -> XxxMessage.send()
  -> shared/sendAPI
  -> 从 sessionStore 读取 token 快照
  -> POST /api/{由类名推导的名称}
  -> Scala Routes / Message.plan / PostgreSQL
```

组件不手写 URL、不读取 token、不解析后端错误。API Message 不读取 React hook，只通过统一发送边界取得当前 token 快照。

## 2. API 目录

```text
src/apis/
  shared/
    APIMessage.ts
    APIError.ts
    apiNameOf.ts
    sendAPI.ts
  accounts/
  bots/
  templates/
  skills/
  deployments/
  conversations/
```

14 个前端业务 Message 与 14 个后端公开 Message 一一对应。公开模板、注册和登录 API 覆盖 `requiresAuthentication = false`，其余 API 自动要求有效 token。沙盒发送状态保持在页面 hook，不进入跨页面 Zustand。

## 3. 状态分类

- 常量：技能中文名、平台中文名、欢迎页能力说明等，放在页面 `constants/`。
- 核心状态：表单输入、提交中状态、API 读取结果，放页面 hook。
- 跨页面核心状态：token 与当前用户，放私有 Zustand store。
- 派生状态：统计卡片、人设完整度、Bot 操作入口等，由 `functions/` 纯函数根据输入计算。
- 提交状态：需要区分结果的操作使用 `MutationState`，状态集合封闭为 `idle / submitting / success / error`，不使用一个普通提示字符串同时代表成功与失败。

Bot 列表、详情、统计不重复写入全局 store，避免出现难以解释的缓存同步逻辑。

## 4. 页面结构

复杂页面采用：

```text
pages/<page>/
  index.tsx       高层业务骨架
  hooks/          请求、核心状态和用户动作协调
  functions/      纯派生计算
  constants/      不随时间变化的选项
  components/     可替换的可视业务区域
```

当前十个页面的 `index.tsx` 均控制在约 12–30 行。以后重做成分步向导、抽屉、弹窗或拖拽工作台时，可以替换 components 和页面骨架，不需要修改 API Message。

## 5. Zustand 边界

`sessionStore.ts` 内部 store 不导出。公开接口为：

```text
useSessionToken()       React 订阅 token
useCurrentUser()        React 订阅当前用户
getSessionTokenSnap()   网络边界读取某刻 token
setSession()            注册或登录成功后写入会话
setCurrentUser()        身份查询成功后更新用户
clearSession()          退出或 token 失效
```

纯函数不会读取 store，页面组件优先使用订阅 hook。

## 6. 交互和美术可替换性

- 请求、状态和 JSX 已分离。
- 页面专属组件与页面同目录，不污染全局 UI。
- 全局通用 Button/Card/Field/StatusBadge 保留在 `components/ui/`。
- `FeedbackMessage` 根据 `MutationState` 选择成功或错误语义；页面不需要自己猜测提示字符串的含义。
- 主题、背景和视觉挂点见 `docs/14-visual-customization-guide.md`。
- 美术重构不应改动 `apis/`；交互流程重构优先替换页面 hook 或组件组合。
- `WorkshopCompanion` 的展开状态属于当前组件的短期 UI 状态，因此使用 `useState`；它不会读取 token、Bot 或 API 数据。
- 工作台 `BuildJourney` 只根据已有 Bot 列表得到链接，不重复保存“当前步骤”，避免产生需要同步的伪状态。

## 7. 输入边界

- URL 中的 `botId` 和表单中的 `conversationId` 仍是浏览器字符串，不能直接当作可信业务 ID。
- `parsePositiveInteger` 是纯函数，只负责把边界字符串转换为合法正整数或 `null`。
- `useBotRouteId` 只负责从 React Router 读取参数并调用纯转换函数；页面 hook 在 ID 非法时进入显式错误状态，不发网络请求。
- 表单文本只在提交边界执行 `trim()`；后端值类型仍负责最终业务校验，前端不会取代后端安全边界。

## 8. 验证

- TypeScript 严格模式通过。
- Vite 生产构建通过。
- 构建产物中保留 Message 类名，路由推导不会因压缩重命名而失效。
- 已与 Scala 后端完成浏览器真实回归：注册、模板读取、创建 Bot 并进入人设页成功，控制台无错误。
- 已验证非法 Bot 路由会显示明确错误，不会继续构造业务 API 请求，控制台无错误。
- 人设保存和部署创建已改为可辨识联合状态；TypeScript 会阻止组件读取不存在状态上的 `message`。
