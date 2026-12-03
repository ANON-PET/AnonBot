package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId

final case class ListBotMemoriesRequest(botId: BotId)

object ListBotMemoriesRequest:
  given Encoder[ListBotMemoriesRequest] = deriveEncoder[ListBotMemoriesRequest]
  given Decoder[ListBotMemoriesRequest] = deriveDecoder[ListBotMemoriesRequest]
