package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId

final case class GetBotDetailRequest(botId: BotId)

object GetBotDetailRequest:
  given Encoder[GetBotDetailRequest] = deriveEncoder[GetBotDetailRequest]
  given Decoder[GetBotDetailRequest] = deriveDecoder[GetBotDetailRequest]
