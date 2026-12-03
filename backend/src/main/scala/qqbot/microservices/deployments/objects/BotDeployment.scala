package qqbot.microservices.deployments.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.shared.model.Timestamp

final case class BotDeployment(
  id: DeploymentId,
  botId: BotId,
  platform: ChatPlatform,
  externalBotId: Option[ExternalBotId],
  authorizedRequesterId: Option[OneBotUserId],
  status: DeploymentStatus,
  lastError: Option[DeploymentErrorMessage],
  lastConnectedAt: Option[Timestamp],
  lastDisconnectedAt: Option[Timestamp],
  lastEventAt: Option[Timestamp],
  connectionAttempts: ConnectionAttemptCount,
  createdAt: Timestamp,
  updatedAt: Timestamp
)

object BotDeployment:
  given Encoder[BotDeployment] = deriveEncoder[BotDeployment]
  given Decoder[BotDeployment] = deriveDecoder[BotDeployment]
