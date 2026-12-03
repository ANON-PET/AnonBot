package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId

final case class DeleteBotRequest(botId: BotId)

object DeleteBotRequest:
  given Encoder[DeleteBotRequest] = deriveEncoder[DeleteBotRequest]
  given Decoder[DeleteBotRequest] = deriveDecoder[DeleteBotRequest]
