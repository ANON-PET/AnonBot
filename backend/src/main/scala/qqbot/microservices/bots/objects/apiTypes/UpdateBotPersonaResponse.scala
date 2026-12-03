package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotProfile

final case class UpdateBotPersonaResponse(bot: BotProfile)

object UpdateBotPersonaResponse:
  given Encoder[UpdateBotPersonaResponse] = deriveEncoder[UpdateBotPersonaResponse]
  given Decoder[UpdateBotPersonaResponse] = deriveDecoder[UpdateBotPersonaResponse]
