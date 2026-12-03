package qqbot.microservices.deployments.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.{
  ConnectorAccessToken,
  ConnectorWebSocketUrl,
  DeploymentId
}

final case class OneBotDeploymentSetup(
  deploymentId: DeploymentId,
  webSocketUrl: ConnectorWebSocketUrl,
  accessToken: ConnectorAccessToken,
  privateMessagesEnabled: Boolean,
  groupMessagesEnabled: Boolean
)

object OneBotDeploymentSetup:
  given Encoder[OneBotDeploymentSetup] = deriveEncoder[OneBotDeploymentSetup]
  given Decoder[OneBotDeploymentSetup] = deriveDecoder[OneBotDeploymentSetup]
