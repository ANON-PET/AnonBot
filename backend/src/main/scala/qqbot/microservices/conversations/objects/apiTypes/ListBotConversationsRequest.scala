package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId

final case class ListBotConversationsRequest(botId: BotId)

object ListBotConversationsRequest:
  given Encoder[ListBotConversationsRequest] = deriveEncoder[ListBotConversationsRequest]
  given Decoder[ListBotConversationsRequest] = deriveDecoder[ListBotConversationsRequest]
