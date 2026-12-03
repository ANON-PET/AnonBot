# 登录与液体玻璃交互框

更新日期：2026-11-01

## 1. 本次解决的问题

原欢迎页只允许注册。注册成功后浏览器保存 token，但一旦 token 失效、被清除或换浏览器，已有账户没有办法重新建立会话。本次新增真实登录链路，而不是只增加一个没有后端行为的登录按钮。

```text
React 登录表单
  -> LoginUserMessage.send()
  -> POST /api/loginuser
  -> AccountsRoutes
  -> LoginUserMessage.plan(connection)
  -> 读取账户凭据
  -> PBKDF2 验证密码
  -> 创建七天会话并返回 token
  -> Zustand 保存当前用户与 token
```

欢迎页现在有“登录 / 注册”两个模式。浏览器记得曾经注册过账户时默认显示登录；首次打开则默认显示注册。用户可随时切换，不会额外增加页面或重复导航。

## 2. 新增的类与边界

- `UserPassword`：8–128 字符的输入值类型，`toString` 固定输出脱敏文本。
- `PasswordSalt`、`PasswordHash`：数据库密码材料的不同领域类型，避免互换。
- `StoredUserCredentials`：账户与密码材料的查询结果。
- `LoginUserMessage`：验证凭据并创建会话的可执行消息。
- `LoginUserResponse`：只返回用户和本次新建的原始 token。
- 前端同名 `LoginUserMessage`：只负责构造请求与声明响应类型。

密码哈希集中在 accounts 服务的 `PasswordHashing` 边界，采用 `PBKDF2WithHmacSHA256`、随机 16 字节盐、210,000 次迭代和 256 位输出。数据库不保存明文密码；密码比较使用常量时间比较。错误用户名与错误密码返回同一条未授权信息，避免泄露账户是否存在。

## 3. 数据库变化

`user_accounts` 增加：

- `password_salt TEXT`
- `password_hash TEXT`
- `user_accounts_password_columns_check`：两列必须同时为空或同时具有规定的 Base64 长度。

Initializer 使用幂等的 `ADD COLUMN IF NOT EXISTS` 和约束存在性检查，因此已有开发数据库可以直接升级。

历史账户是在密码功能出现前创建的，因此两列允许同时为空。这些历史账户的现有未过期 token 仍可使用，但不能使用密码登录；若需要长期保留，应以后增加一次“设置密码”流程。新注册账户没有这个限制。

## 4. 液体 UI 的使用方式

用户提供的 `liquid-ui-plugins.zip` 包含多个完整插件/渲染器。为了保持课程项目可讲解、避免引入大体量 WebGL 和注入脚本，本项目只采用 `dsh-glass-composer` 的视觉参数：

- `blur(28px) saturate(1.8)` 的玻璃表面。
- 深色半透明底、内侧高光和分层阴影。
- 旋转圆锥渐变边框与弥散辉光。
- 聚焦、悬停、按下与减少动态效果状态。

实现仍是普通 React 表单和本地 CSS，键盘、自动填充、密码输入和表单提交语义不会被装饰层破坏。资源包中的插件脚本没有被执行或复制进运行环境。

来源说明与 MIT 许可保存在：

- `frontend/public/assets/liquid-ui/ATTRIBUTION.md`
- `frontend/public/assets/liquid-ui/LICENSE-dsh-glass-composer.txt`

## 5. 验证结果

- Scala 3.4.2 全量源文件编译通过。
- TypeScript 严格检查通过。
- Vite 生产构建通过。
- HTTP 验证：注册 200、错误密码 401、正确密码登录 200、登录 token 获取当前用户 200。
- PostgreSQL 已存在两列密码材料和长度一致性约束；临时验证账户已删除。
