package qqbot.microservices.deployments.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.deployments.objects.ChatPlatform
import qqbot.microservices.deployments.objects.ExternalBotId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId

final case class CreateDeploymentRequest(
  botId: BotId,
  platform: ChatPlatform,
  externalBotId: Option[ExternalBotId],
  authorizedRequesterId: Option[OneBotUserId]
)

object CreateDeploymentRequest:
  given Encoder[CreateDeploymentRequest] = deriveEncoder[CreateDeploymentRequest]
  given Decoder[CreateDeploymentRequest] = deriveDecoder[CreateDeploymentRequest]
