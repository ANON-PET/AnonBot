package qqbot.microservices.deployments.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.DeploymentId

final case class RegenerateOneBotSetupRequest(deploymentId: DeploymentId)

object RegenerateOneBotSetupRequest:
  given Encoder[RegenerateOneBotSetupRequest] = deriveEncoder[RegenerateOneBotSetupRequest]
  given Decoder[RegenerateOneBotSetupRequest] = deriveDecoder[RegenerateOneBotSetupRequest]
