# Code Review 阅读与讲解顺序

这次不要从 `Main.scala` 开始，也不要试图一次读完全部文件。先沿着“修改 Bot 人设”这一条完整链路阅读，它同时包含值类型、复合对象、API Message、Table、Routes 和 React 状态。

## 1. 第一组：先看类型为什么存在

按顺序打开：

1. `backend/src/main/scala/qqbot/microservices/bots/objects/BotId.scala`
2. `backend/src/main/scala/qqbot/microservices/bots/objects/BotName.scala`
3. `backend/src/main/scala/qqbot/microservices/bots/objects/BotStatus.scala`
4. `backend/src/main/scala/qqbot/microservices/bots/objects/BotPersona.scala`
5. `backend/src/main/scala/qqbot/microservices/bots/objects/BotProfile.scala`

讲解时回答四个问题：

- 这个类型代表哪个业务概念？
- 它阻止了哪一种误用？
- 非法值在哪个边界被拒绝？
- JSON 里最终是什么形状？

可以这样解释：`BotName` 底层仍然使用 `String`，但系统内部不直接传裸字符串。`fromString` 统一完成去空格和长度校验，因此任意 `BotName` 都已经通过同一套规则。字符串只存在于 HTTP、JSON、表单和 JDBC 等边界；进入领域层后变成有含义的类型。

`BotStatus` 使用 enum，是因为状态集合是有限的。`match` 必须覆盖所有状态，不能在不同文件中随意拼写 `"runing"` 之类的无效字符串。

## 2. 第二组：看一次业务操作怎样执行

按顺序打开：

1. `backend/src/main/scala/qqbot/microservices/bots/api/UpdateBotPersonaMessage.scala`
2. `backend/src/main/scala/qqbot/microservices/bots/tables/BotProfileTable/BotProfileTable.scala`
3. `backend/src/main/scala/qqbot/microservices/bots/routes/BotsRoutes.scala`

讲解重点：

- Message 构造参数已经是可信 `UserId`、`BotId` 和 `BotPersona`，不是任意字符串集合。
- `plan(connection)` 按顺序表达：查询 Bot、确认存在、检查所有权、更新人设、返回响应。
- Table 的 SQL 是私有值，外部只能调用返回 `IO[T]` 的公开方法。
- Routes 把前端 token 转换后的可信用户 ID 放进 Message；前端不能自己声明 `ownerId`。
- Route 只做边界工作，不把权限判断或 SQL 塞进路由器。

## 3. 第三组：看 React 怎样调用同一条链路

按顺序打开：

1. `frontend/src/apis/shared/APIMessage.ts`
2. `frontend/src/apis/shared/sendAPI.ts`
3. `frontend/src/apis/bots/UpdateBotPersonaMessage.ts`
4. `frontend/src/pages/personaStudio/hooks/usePersonaStudioPage.ts`
5. `frontend/src/shared/types/MutationState.ts`
6. `frontend/src/pages/personaStudio/components/PersonaForm.tsx`
7. `frontend/src/pages/personaStudio/index.tsx`

讲解重点：

- API class 的构造参数描述请求输入，`send()` 表达网络副作用。
- 页面 hook 保存表单核心状态，并协调读取与提交。
- `checks` 是根据 `persona` 纯计算的派生状态，不重复保存。
- `MutationState` 封闭为 `idle / submitting / success / error`。组件必须先判断状态，成功和失败不会再混成一个没有含义的普通字符串。
- 组件只根据 props 生成 JSX；以后更换页面布局和美术时，不需要修改后端 Message。

## 4. 拿到任意文件时应该讲什么

不要逐行翻译语法，按这个模板讲：

1. **职责**：这个文件只负责什么？明确说它不负责什么。
2. **输入**：输入是否已经是强类型？是否来自非可信边界？
3. **输出**：返回普通值、`Option`、联合状态还是 `IO`？为什么？
4. **规则**：哪些非法状态被类型或构造函数排除？
5. **副作用**：数据库、网络和本地存储发生在哪里？
6. **调用关系**：谁调用它，它又调用谁？

如果一个文件无法用这六点讲清楚，通常说明职责可能混杂，值得在 Code Review 中标记。

## 5. 这次 Review 暂时不要深挖

- CSS 颜色和间距：它们是可替换美术，不是当前类型系统重点。
- 外部 QQ 和大模型接入：当前明确没有实现，不能把 Pending 配置讲成已经部署成功。
- 每一条 SQL 的语法细节：先理解 Table 为什么是数据库副作用边界。
- 全部 83 个 case class：先掌握一条完整业务链，再用相同方法抽查其他服务。

## 6. 可以向老师总结的核心句子

> 项目不是为了消灭 String，而是限制 String 出现的位置。非可信字符串在 HTTP、JSON、表单和 JDBC 边界被解析；领域层使用 BotName、BotId、BotPersona 和 enum 表达含义。业务步骤放在 Message.plan，SQL 封装在 Table，令牌只在 Routes 边界转换为可信用户身份。React 把核心状态、派生状态和网络副作用分开，因此页面可以重做而不破坏 API 契约。
