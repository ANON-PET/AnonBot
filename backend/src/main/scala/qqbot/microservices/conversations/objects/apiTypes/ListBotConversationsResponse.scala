package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.conversations.objects.Conversation

final case class ListBotConversationsResponse(conversations: List[Conversation])

object ListBotConversationsResponse:
  given Encoder[ListBotConversationsResponse] = deriveEncoder[ListBotConversationsResponse]
  given Decoder[ListBotConversationsResponse] = deriveDecoder[ListBotConversationsResponse]
