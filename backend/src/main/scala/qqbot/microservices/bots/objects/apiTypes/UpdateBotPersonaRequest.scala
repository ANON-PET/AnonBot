package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.objects.BotPersona

final case class UpdateBotPersonaRequest(
  botId: BotId,
  persona: BotPersona
)

object UpdateBotPersonaRequest:
  given Encoder[UpdateBotPersonaRequest] = deriveEncoder[UpdateBotPersonaRequest]
  given Decoder[UpdateBotPersonaRequest] = deriveDecoder[UpdateBotPersonaRequest]
