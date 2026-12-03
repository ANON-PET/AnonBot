# 最小记忆系统与本地消息整理

更新日期：2026-11-04

## 1. 本阶段实际完成

- 主回答模型和上下文整理模型分离：默认由 DeepSeek 回答，Ollama 只整理较早消息。
- Web 沙盒继续读取最近 20 条短期上下文；整理时保留最近 4 条原文。
- 每累计 12 条尚未总结的消息，或创建者点击“结束本轮并整理记忆”时，尝试生成一条 Bot 级长期记忆。
- 长期记忆参与后续系统提示词，并明确记录来源、范围与可见性。
- 创建者可以在独立页面查看和删除长期记忆。
- 人设页可请求模型生成结构化草案，但草案必须由用户检查并手动保存。
- 工作台可删除由模板创建的 Bot；外键级联清理它的技能、部署、对话、生成状态和记忆。

仍未实现：SSE 流式输出、人工编辑记忆、群成员级记忆、向量检索、人设/技能版本回滚。SnowLuma/OneBot 私聊链路已经实现到代码边界，但尚未在 Windows 上完成真实 QQ 联调，不能报告为已经上线。

## 2. 模型职责

```text
最近 20 条消息
  -> 若超过 4 条，Ollama 尝试把较早部分压成一段上下文
  -> 原样保留最近 4 条
  -> DeepSeek 生成最终回答
  -> 保存用户消息、回答和生成状态
  -> 尚未总结的消息达到 12 条时生成长期摘要
```

Ollama 整理失败时，系统把原始短期上下文直接交给 DeepSeek；不会让 Ollama 接管最终回答。`ClientRequestId` 继续负责网络层幂等，两者不要混为同一种“防抖”。

环境变量：

```text
QQBOT_PRIMARY_MODEL_PROVIDER=deepseek
QQBOT_CONTEXT_CONDENSER=ollama
QQBOT_DEEPSEEK_API_KEY=<只放后端环境>
QQBOT_OLLAMA_URL=http://127.0.0.1:11434/api/chat
QQBOT_OLLAMA_MODEL=qwen3:8b
```

如果本机暂时不用 Ollama，把 `QQBOT_CONTEXT_CONDENSER` 设为 `disabled`。

## 3. 记忆类型与数据库

只新增一张 `bot_memories` 表，避免把最小作业扩张成复杂知识库。

- `BotMemoryId`：正整数 ID。
- `MemoryContent`：1—2000 字符；系统提示词只读取最新 5 条可供模型使用的记忆，避免无界增长。
- `MemorySource`：当前只有 `conversation_summary`。
- `MemoryScope`：当前只有 `bot`。
- `MemoryVisibility`：`owner_and_model` 或 `owner_only`。
- `coveredThroughMessageId`：标记摘要覆盖到哪条消息，防止重复总结。

公开 API 只有 `ListBotMemoriesMessage` 和 `DeleteBotMemoryMessage`。自动总结是沙盒发送流程的内部步骤，没有增加无意义的前端 API。

## 4. 新增操作与对齐

| 后端 Message | 前端 class | 用途 |
|---|---|---|
| `DeleteBotMessage` | `DeleteBotMessage` | 删除创建出的 Bot |
| `GenerateBotPersonaMessage` | `GenerateBotPersonaMessage` | 生成可检查、未自动保存的人设草案 |
| `ListBotMemoriesMessage` | `ListBotMemoriesMessage` | 查看 Bot 记忆 |
| `DeleteBotMemoryMessage` | `DeleteBotMemoryMessage` | 删除指定记忆 |
| `SummarizeSandboxMemoryMessage` | `SummarizeSandboxMemoryMessage` | 主动结束本轮并整理尚未覆盖的消息 |

项目当前共 10 张表、21 个前端公开路由、24 个后端可执行 Message（其中包括内部 token 解析、共享回复流程和 OneBot 事件处理）。21 个公开后端路由均有同名的前端 API class。

## 5. 课堂讲解重点

1. `String` 只留在 HTTP/JSON/SQL 边界；业务中使用 `MemoryContent`、`MemorySource`、`MemoryScope` 等类型。
2. `BotMemoryTable` 只封装 SQL，不决定何时总结。
3. `ConversationMemoryMaintainer` 决定阈值和总结流程，但不暴露路由。
4. `ConversationContextCondenser` 是可失败的本地优化，失败不会改变主业务语义。
5. 删除权限依据路由解析后的可信 `UserId`，不是前端提交的 ownerId。
