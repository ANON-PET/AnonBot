package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotProfile

final case class ListMyBotsResponse(bots: List[BotProfile])

object ListMyBotsResponse:
  given Encoder[ListMyBotsResponse] = deriveEncoder[ListMyBotsResponse]
  given Decoder[ListMyBotsResponse] = deriveDecoder[ListMyBotsResponse]
