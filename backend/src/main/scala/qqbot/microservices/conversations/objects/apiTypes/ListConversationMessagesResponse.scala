package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.conversations.objects.ChatMessage

final case class ListConversationMessagesResponse(messages: List[ChatMessage])

object ListConversationMessagesResponse:
  given Encoder[ListConversationMessagesResponse] =
    deriveEncoder[ListConversationMessagesResponse]
  given Decoder[ListConversationMessagesResponse] =
    deriveDecoder[ListConversationMessagesResponse]
