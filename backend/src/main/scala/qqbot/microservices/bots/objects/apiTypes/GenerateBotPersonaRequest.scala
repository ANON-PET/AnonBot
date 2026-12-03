package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.{BotId, PersonaGenerationBrief}

final case class GenerateBotPersonaRequest(
  botId: BotId,
  brief: PersonaGenerationBrief
)

object GenerateBotPersonaRequest:
  given Encoder[GenerateBotPersonaRequest] = deriveEncoder[GenerateBotPersonaRequest]
  given Decoder[GenerateBotPersonaRequest] = deriveDecoder[GenerateBotPersonaRequest]
