package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId
import qqbot.shared.model.Timestamp

final case class GetBotStatisticsResponse(
  botId: BotId,
  totalConversations: Long,
  totalMessages: Long,
  activeDeployments: Int,
  lastActiveAt: Option[Timestamp]
)

object GetBotStatisticsResponse:
  given Encoder[GetBotStatisticsResponse] = deriveEncoder[GetBotStatisticsResponse]
  given Decoder[GetBotStatisticsResponse] = deriveDecoder[GetBotStatisticsResponse]
