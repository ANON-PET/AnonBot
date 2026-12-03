# 第二阶段：运行配置、数据库连接池与 HTTP 入口

## 1. 新增运行链路

```text
HTTP POST /api/{apiName}
  -> 解析 JSON 和 Bearer token
  -> 从 HikariCP 借用 JDBC Connection
  -> APIMessageRouter
  -> RegisteredRoute 解析 token、开启事务
  -> Message.plan(connection)
  -> 成功 commit / 失败 rollback
  -> JSON 响应
  -> Connection 自动归还连接池
```

应用启动时先读取环境配置、创建连接池，并按外键依赖顺序运行 9 个 TableInitializer；只有初始化成功后才启动 HTTP 服务器。

## 2. 配置类型

数据库配置没有使用一个 `Map[String, String]` 在系统内部到处传递，而是定义：

- `JdbcUrl`
- `DatabaseUsername`
- `DatabasePassword`
- `DatabasePoolSize`
- `DatabaseConfig`
- `ApplicationConfig`

数据库原始环境变量只在 `ApplicationConfig.load` 边界读取；模型变量只在 `ModelProviderFactory` 边界读取。进入连接池或模型 Provider 前已经完成 URL、模型名、非空值、端口和池大小校验。密码与模型密钥类型的 `toString` 会隐藏实际内容，避免普通日志意外显示秘密。

## 3. 环境变量

项目根目录的 `env.example.txt` 展示了全部配置名称。它只是说明文件，后端不会自动读取：

```text
QQBOT_HOST=0.0.0.0
QQBOT_PORT=8080
QQBOT_DB_URL=jdbc:postgresql://localhost:5432/qqbot
QQBOT_DB_USER=qqbot
QQBOT_DB_PASSWORD=replace-with-local-password
QQBOT_DB_POOL_SIZE=10
QQBOT_PRIMARY_MODEL_PROVIDER=deepseek
QQBOT_CONTEXT_CONDENSER=ollama
QQBOT_DEEPSEEK_URL=https://api.deepseek.com/chat/completions
QQBOT_DEEPSEEK_MODEL=deepseek-flash
QQBOT_DEEPSEEK_API_KEY=replace-with-deepseek-api-key
QQBOT_OLLAMA_URL=http://127.0.0.1:11434/api/chat
QQBOT_OLLAMA_MODEL=qwen3:8b
```

只有 `QQBOT_DB_PASSWORD` 必须显式提供。选择 DeepSeek 时还必须提供 `QQBOT_DEEPSEEK_API_KEY`；模型密钥只在后端读取。其他字段有本地开发默认值，但生产环境仍应明确配置。请通过当前进程环境变量提供真实值，不要把包含真实密码或密钥的配置文件提交或随作业上传。

## 4. HTTP 接口

### 健康检查

```http
GET /health
```

返回：

```json
{"status":"ok"}
```

### 调用业务 API

所有已注册 API 使用：

```http
POST /api/{apiName}
Content-Type: application/json
Authorization: Bearer <token>
```

例如注册用户不需要 token：

```bash
curl -X POST http://localhost:8080/api/registeruser \
  -H 'Content-Type: application/json' \
  -d '{"username":"alice","displayName":"Alice","password":"example-password"}'
```

无请求体 API 可以发送空请求体；HTTP 边界会把它解释为 `{}`。认证 API 必须携带 Bearer token。

## 5. 错误类型

`ApiErrorCode` 是封闭枚举，不使用随意拼写的错误代码字符串：

| 领域错误 | HTTP 状态 | code |
| --- | ---: | --- |
| Validation | 400 | `validation` |
| Unauthorized | 401 | `unauthorized` |
| Forbidden | 403 | `forbidden` |
| NotFound | 404 | `not_found` |
| UnknownAPI | 404 | `unknown_api` |
| Conflict | 409 | `conflict` |
| 未预期错误 | 500 | `internal` |

内部异常不会把数据库信息直接返回给前端。

## 6. 当前验证边界

全部 164 个 Scala 源文件已经真实编译通过。PostgreSQL 17.11 中的 9 张表已由 Main 自动初始化，健康检查、核心业务 API 与沙盒失败/重试/去重边界已完成真实 HTTP 集成验证。

本地验证使用权限受限的 `qqbot` 开发角色。应用角色不是 PostgreSQL 超级用户，也没有创建数据库或角色的权限。
