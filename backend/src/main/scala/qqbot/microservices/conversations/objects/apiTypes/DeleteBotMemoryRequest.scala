package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.conversations.objects.BotMemoryId

final case class DeleteBotMemoryRequest(botId: BotId, memoryId: BotMemoryId)

object DeleteBotMemoryRequest:
  given Encoder[DeleteBotMemoryRequest] = deriveEncoder[DeleteBotMemoryRequest]
  given Decoder[DeleteBotMemoryRequest] = deriveDecoder[DeleteBotMemoryRequest]
