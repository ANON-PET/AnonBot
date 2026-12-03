package qqbot.microservices.deployments.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.BotDeployment

final case class RegenerateOneBotSetupResponse(
  deployment: BotDeployment,
  oneBotSetup: OneBotDeploymentSetup
)

object RegenerateOneBotSetupResponse:
  given Encoder[RegenerateOneBotSetupResponse] = deriveEncoder[RegenerateOneBotSetupResponse]
  given Decoder[RegenerateOneBotSetupResponse] = deriveDecoder[RegenerateOneBotSetupResponse]
