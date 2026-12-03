package qqbot.microservices.deployments.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.BotDeployment

final case class CreateDeploymentResponse(
  deployment: BotDeployment,
  oneBotSetup: Option[OneBotDeploymentSetup]
)

object CreateDeploymentResponse:
  given Encoder[CreateDeploymentResponse] = deriveEncoder[CreateDeploymentResponse]
  given Decoder[CreateDeploymentResponse] = deriveDecoder[CreateDeploymentResponse]
