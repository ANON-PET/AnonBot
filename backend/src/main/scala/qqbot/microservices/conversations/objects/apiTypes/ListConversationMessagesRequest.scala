package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.conversations.objects.ConversationId

final case class ListConversationMessagesRequest(
  conversationId: ConversationId
)

object ListConversationMessagesRequest:
  given Encoder[ListConversationMessagesRequest] =
    deriveEncoder[ListConversationMessagesRequest]
  given Decoder[ListConversationMessagesRequest] =
    deriveDecoder[ListConversationMessagesRequest]
