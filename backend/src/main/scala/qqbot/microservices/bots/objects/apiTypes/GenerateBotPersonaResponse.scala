package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotPersona

final case class GenerateBotPersonaResponse(persona: BotPersona)

object GenerateBotPersonaResponse:
  given Encoder[GenerateBotPersonaResponse] = deriveEncoder[GenerateBotPersonaResponse]
  given Decoder[GenerateBotPersonaResponse] = deriveDecoder[GenerateBotPersonaResponse]
