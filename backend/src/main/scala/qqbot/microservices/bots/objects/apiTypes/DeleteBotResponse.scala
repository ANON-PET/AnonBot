package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId

final case class DeleteBotResponse(deletedBotId: BotId)

object DeleteBotResponse:
  given Encoder[DeleteBotResponse] = deriveEncoder[DeleteBotResponse]
  given Decoder[DeleteBotResponse] = deriveDecoder[DeleteBotResponse]
