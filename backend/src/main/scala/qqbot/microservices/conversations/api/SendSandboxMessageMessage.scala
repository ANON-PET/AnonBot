package qqbot.microservices.conversations.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.conversations.objects.*
import qqbot.microservices.conversations.objects.apiTypes.SendSandboxMessageResponse
import qqbot.microservices.conversations.tables.ConversationTable.ConversationTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class SendSandboxMessageMessage(
  trustedUserId: UserId,
  botId: BotId,
  clientRequestId: ClientRequestId,
  content: MessageContent
) extends APIMessage[SendSandboxMessageResponse]:
  override def plan(connection: Connection): IO[SendSandboxMessageResponse] =
    for
      bot <- BotProfileTable
        .findById(connection, botId)
        .flatMap(
          IO.fromOption(_)(BackendError.NotFound("BotProfile", botId.value.toString))
        )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else
          IO.raiseError(
            BackendError.Forbidden("Only the Bot owner can use its sandbox")
          )
      title <- IO.fromEither(
        ConversationTitle
          .fromString(s"${bot.name.value} Web Sandbox")
          .left
          .map(BackendError.Validation.apply)
      )
      conversation <- ConversationTable.getOrCreateWebSandbox(
        connection,
        botId,
        title
      )
      result <- GenerateConversationReplyMessage(
        bot = bot,
        conversation = conversation,
        clientRequestId = clientRequestId,
        content = content
      ).plan(connection)
    yield SendSandboxMessageResponse(
      conversationId = conversation.id,
      userMessage = result.userMessage,
      assistantMessage = result.assistantMessage,
      generation = result.generation,
      canRetry = result.generation.canRetry
    )

object SendSandboxMessageMessage:
  given Encoder[SendSandboxMessageMessage] = deriveEncoder[SendSandboxMessageMessage]
  given Decoder[SendSandboxMessageMessage] = deriveDecoder[SendSandboxMessageMessage]
