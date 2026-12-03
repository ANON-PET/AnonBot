package qqbot.microservices.conversations.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.model.ModelProviderFactory
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.conversations.objects.apiTypes.SummarizeSandboxMemoryResponse
import qqbot.microservices.conversations.tables.ConversationTable.ConversationTable
import qqbot.microservices.conversations.utils.ConversationMemoryMaintainer
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class SummarizeSandboxMemoryMessage(
  trustedUserId: UserId,
  botId: BotId
) extends APIMessage[SummarizeSandboxMemoryResponse]:
  override def plan(connection: Connection): IO[SummarizeSandboxMemoryResponse] =
    for
      bot <- BotProfileTable.findById(connection, botId).flatMap(
        IO.fromOption(_)(BackendError.NotFound("BotProfile", botId.value.toString))
      )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else IO.raiseError(BackendError.Forbidden("Only the Bot owner can summarize its sandbox"))
      conversation <- ConversationTable.findWebSandboxByBotId(connection, botId).flatMap(
        IO.fromOption(_)(BackendError.NotFound("WebSandboxConversation", botId.value.toString))
      )
      primary <- ModelProviderFactory.loadPrimary(connection, trustedUserId)
      localCondenser <- ModelProviderFactory.loadContextCondenser
      preferred = localCondenser.getOrElse(primary)
      firstAttempt <- ConversationMemoryMaintainer
        .summarizeNow(connection, botId, conversation.id, preferred)
        .attempt
      memory <- firstAttempt match
        case Right(value) => IO.pure(value)
        case Left(_) if localCondenser.nonEmpty =>
          ConversationMemoryMaintainer.summarizeNow(
            connection,
            botId,
            conversation.id,
            primary
          )
        case Left(problem) => IO.raiseError(problem)
    yield SummarizeSandboxMemoryResponse(memory)

object SummarizeSandboxMemoryMessage:
  given Encoder[SummarizeSandboxMemoryMessage] = deriveEncoder[SummarizeSandboxMemoryMessage]
  given Decoder[SummarizeSandboxMemoryMessage] = deriveDecoder[SummarizeSandboxMemoryMessage]
