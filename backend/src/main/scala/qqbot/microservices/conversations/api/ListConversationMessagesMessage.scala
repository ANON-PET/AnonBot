package qqbot.microservices.conversations.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.conversations.objects.ConversationId
import qqbot.microservices.conversations.objects.apiTypes.ListConversationMessagesResponse
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.conversations.tables.ChatMessageTable.ChatMessageTable
import qqbot.microservices.conversations.tables.ConversationTable.ConversationTable
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class ListConversationMessagesMessage(
  trustedUserId: UserId,
  conversationId: ConversationId
) extends APIMessage[ListConversationMessagesResponse]:
  override def plan(connection: Connection): IO[ListConversationMessagesResponse] =
    for
      conversation <- ConversationTable
        .findById(connection, conversationId)
        .flatMap(
          IO.fromOption(_)(
            BackendError.NotFound("Conversation", conversationId.value.toString)
          )
        )
      bot <- BotProfileTable
        .findById(connection, conversation.botId)
        .flatMap(
          IO.fromOption(_)(
            BackendError.NotFound("BotProfile", conversation.botId.value.toString)
          )
        )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else
          IO.raiseError(
            BackendError.Forbidden(
              "Only the Bot owner can view conversation messages"
            )
          )
      messages <- ChatMessageTable.listByConversationId(
        connection,
        conversationId
      )
    yield ListConversationMessagesResponse(messages)

object ListConversationMessagesMessage:
  given Encoder[ListConversationMessagesMessage] =
    deriveEncoder[ListConversationMessagesMessage]
  given Decoder[ListConversationMessagesMessage] =
    deriveDecoder[ListConversationMessagesMessage]
