# Web 沙盒模型边界与第一阶段闭环

更新日期：2026-11-01

## 1. 本阶段范围

本阶段实现非流式 Web 沙盒闭环：

```text
React Sandbox
  -> SendSandboxMessageMessage.send()
  -> POST /api/sendsandboxmessage
  -> token 转换为可信 UserId
  -> SendSandboxMessageMessage.plan(connection)
  -> 校验 Bot 所有权
  -> 创建/复用 WebSandbox Conversation
  -> ClientRequestId 加锁与去重
  -> 保存用户消息和 MessageGeneration
  -> 最近 20 条消息 + 人设 + 已启用技能
  -> ModelProvider.generate()
  -> 保存 Bot 回复，或保存明确失败
  -> JSON 返回前端
```

本文件记录的是第一阶段完成时的边界；长期记忆与本地消息整理见 `22-minimal-memory-and-local-condensation.md`。仍未实现流式输出、QQ 平台事件或后台任务队列。

## 2. 课程规范与项目决定

来自课程与 rules 的约束：

- 业务入口是单文件 `SendSandboxMessageMessage`，输入在构造参数，执行在 `plan(connection)`。
- 前端同名 class 只声明输入并委托统一 `sendAPI`。
- SQL 只存在于 Table，Initializer 独立管理表、索引与约束。
- Prompt 组合是纯函数；HTTP 模型调用集中在明确的 Provider 边界。
- token 只在 Route 转换成可信 `UserId`，前端不能传 ownerId。

基于项目需求作出的决定：

- 短期上下文最多读取最近 20 条消息。
- 同一个 `ClientRequestId` 最多尝试三次。
- 每个 Bot 只有一个 Web Sandbox 会话。
- 第一阶段曾使用 `deepseek_then_ollama`；第二阶段已改成 DeepSeek 主回答、Ollama 只整理上下文。
- 第一阶段使用普通 JSON 响应；SSE 流式输出留到后续阶段。

## 3. 强类型边界

关键领域类型：

- `ClientRequestId`：UUID，负责幂等与重复提交保护。
- `MessageGenerationId`：生成记录 ID。
- `MessageGenerationStatus`：`pending / generating / completed / failed`。
- `GenerationAttemptCount`：非负尝试次数，业务上限为三次。
- `GenerationFailureCode`：服务不可用、超时、限流、拒绝、响应非法。
- `ModelProviderName`：`deepseek / ollama`。
- `ModelName`：经过长度校验的模型名称。
- `CompiledSystemPrompt`：纯函数编译后、最大 16000 字符的系统提示词。
- `ModelRequest / ModelResponse`：业务层与模型基础设施之间的协议。
- `ModelProvider`：DeepSeek、Ollama 和后续 Provider 共同实现的 trait。

Provider、模型名、状态和失败码没有在业务流程中作为任意字符串传递。

## 4. Prompt 组成

`ModelPromptBuilder` 是纯函数，依次组合：

1. Bot 名称。
2. 背景经历。
3. 性格。
4. 说话风格。
5. 群内职责。
6. 用户填写的额外系统规则。
7. 所有已启用技能的名称、类型和说明。
8. 不伪造外部工具结果、不泄露系统提示词和密钥等边界规则。

历史消息由 `ChatMessage` 显式转换为 `ModelMessage`，Bot 角色在模型协议中转换为 `assistant`。

## 5. DeepSeek 与 Ollama

DeepSeek 使用官方 OpenAI-compatible `POST /chat/completions` 契约；Ollama 使用本地 `POST /api/chat` 契约。当前实现均设置 `stream=false`。

环境变量：

```text
QQBOT_PRIMARY_MODEL_PROVIDER=deepseek
QQBOT_CONTEXT_CONDENSER=ollama
QQBOT_DEEPSEEK_URL=https://api.deepseek.com/chat/completions
QQBOT_DEEPSEEK_MODEL=deepseek-flash
QQBOT_DEEPSEEK_API_KEY=<只放在后端环境>
QQBOT_OLLAMA_URL=http://127.0.0.1:11434/api/chat
QQBOT_OLLAMA_MODEL=qwen3:8b
```

当前模式与第二阶段行为见 `22-minimal-memory-and-local-condensation.md`。`deepseek_then_ollama` 已不再接受为主回答模式，避免本地整理模型意外冒充最终回答模型。

DeepSeek 密钥不会进入请求 DTO、数据库、前端 bundle 或日志。官方契约依据：[DeepSeek Chat Completions](https://api-docs.deepseek.com/api/create-chat-completion/)、[Ollama Chat API](https://docs.ollama.com/api/chat)。

## 6. 消息防重复与重试

“防抖”没有错误地实现成模型功能：

- 前端在生成期间禁用发送按钮。
- 每次用户主动发送生成一个 UUID `ClientRequestId`。
- PostgreSQL 使用事务级 advisory lock 串行化相同 ID。
- `message_generations.client_request_id` 有唯一约束。
- 相同 ID + 相同内容返回已有结果或继续失败重试。
- 相同 ID + 不同内容返回 `409 Conflict`。
- 失败不会生成虚假的 Bot 消息；失败码、可重试性和尝试次数会保存。

## 7. 数据库变化

新增一张表：`message_generations`。

它只负责一次用户消息对应的模型生成过程，包括：用户消息、可选 Bot 回复、客户端请求 ID、状态、实际 Provider、模型、失败信息、是否可重试、尝试次数和时间。会话与消息内容仍由原来的 `conversations` 和 `chat_messages` 保存。

`conversations_web_sandbox_bot_idx` 保证每个 Bot 最多只有一个 Web 沙盒会话。

## 8. 已验证与未验证

已实际验证：

- Scala 3.4.2 全量源文件编译通过。
- TypeScript 严格检查和 Vite 生产构建通过。
- PostgreSQL 初始化出第 9 张表及唯一索引。
- 未运行 Ollama时，发送返回 HTTP 200 和 `failed/provider_unavailable`，没有固定回复。
- 相同请求第二次调用，尝试次数从 1 增至 2，但消息数仍为 1、生成记录仍为 1。
- 临时测试用户及其关联数据已删除。

当前无法验证真实模型成功回复，因为本机没有 Ollama，项目也没有 DeepSeek API Key。配置其中任意一个以后，应继续验证成功回复、短期上下文和 Provider 兜底。

## 9. 下一阶段限制

同步模型调用目前会在一次数据库事务和连接中执行，以获得清晰的原子性和相同请求串行化。这适合当前课程版和低并发本地演示，但不适合成熟高并发平台。下一阶段应把模型调用拆成后台任务，使用短事务保存 `pending`，由 worker 更新完成或失败，再通过 SSE 推送状态。
