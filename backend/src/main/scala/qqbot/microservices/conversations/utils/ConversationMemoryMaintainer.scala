package qqbot.microservices.conversations.utils

import cats.effect.IO
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.conversations.model.ModelProvider
import qqbot.microservices.conversations.objects.*
import qqbot.microservices.conversations.objects.model.*
import qqbot.microservices.conversations.tables.BotMemoryTable.BotMemoryTable
import qqbot.microservices.conversations.tables.ChatMessageTable.ChatMessageTable
import qqbot.shared.model.BackendError

import java.sql.Connection

private[conversations] object ConversationMemoryMaintainer:
  private val SummaryThreshold = 12

  def summarizeWhenThresholdReached(
    connection: Connection,
    botId: BotId,
    conversationId: ConversationId,
    provider: ModelProvider
  ): IO[Unit] =
    for
      latestCovered <- BotMemoryTable.findLatestCoveredMessageId(
        connection,
        conversationId
      )
      unsummarized <- ChatMessageTable.listAfterIdByConversationId(
        connection,
        conversationId,
        latestCovered
      )
      _ <-
        if unsummarized.size < SummaryThreshold then IO.unit
        else createSummary(connection, botId, conversationId, unsummarized, provider).void
    yield ()

  def summarizeNow(
    connection: Connection,
    botId: BotId,
    conversationId: ConversationId,
    provider: ModelProvider
  ): IO[Option[BotMemory]] =
    for
      latestCovered <- BotMemoryTable.findLatestCoveredMessageId(
        connection,
        conversationId
      )
      unsummarized <- ChatMessageTable.listAfterIdByConversationId(
        connection,
        conversationId,
        latestCovered
      )
      memory <-
        if unsummarized.isEmpty then IO.pure(None)
        else createSummary(connection, botId, conversationId, unsummarized, provider)
    yield memory

  private def createSummary(
    connection: Connection,
    botId: BotId,
    conversationId: ConversationId,
    messages: List[ChatMessage],
    provider: ModelProvider
  ): IO[Option[BotMemory]] =
    buildRequest(messages) match
      case Left(_) => IO.pure(None)
      case Right(request) =>
        provider.generate(request).flatMap { response =>
          IO.fromEither(
            MemoryContent.fromString(response.content.value)
              .left.map(BackendError.Validation.apply)
          )
            .flatMap(content =>
              BotMemoryTable.insertConversationSummary(
                connection,
                botId,
                conversationId,
                content,
                messages.last.id
              )
            )
        }

  private def buildRequest(
    messages: List[ChatMessage]
  ): Either[String, ModelRequest] =
    CompiledSystemPrompt.fromString(
      "你是对话记忆整理器。只提取未来仍有价值的稳定事实、用户偏好、Bot 承诺和未完成事项；忽略寒暄与一次性内容，不得添加新事实。输出简洁中文摘要，并避免记录密码、token 等敏感信息。"
    ).map { prompt =>
      ModelRequest(
        systemPrompt = prompt,
        messages = ModelPromptBuilder.buildRecentContext(messages),
        temperature = ModelTemperature.precise,
        maxOutputTokens = ModelMaxOutputTokens.contextSummary
      )
    }
