package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId

final case class GetBotStatisticsRequest(botId: BotId)

object GetBotStatisticsRequest:
  given Encoder[GetBotStatisticsRequest] =
    deriveEncoder[GetBotStatisticsRequest]
  given Decoder[GetBotStatisticsRequest] =
    deriveDecoder[GetBotStatisticsRequest]
