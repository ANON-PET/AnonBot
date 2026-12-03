package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotProfile

final case class CreateBotResponse(bot: BotProfile)

object CreateBotResponse:
  given Encoder[CreateBotResponse] = deriveEncoder[CreateBotResponse]
  given Decoder[CreateBotResponse] = deriveDecoder[CreateBotResponse]
