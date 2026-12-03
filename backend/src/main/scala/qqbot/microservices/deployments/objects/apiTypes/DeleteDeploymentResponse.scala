package qqbot.microservices.deployments.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.DeploymentId

final case class DeleteDeploymentResponse(deletedDeploymentId: DeploymentId)

object DeleteDeploymentResponse:
  given Encoder[DeleteDeploymentResponse] = deriveEncoder[DeleteDeploymentResponse]
  given Decoder[DeleteDeploymentResponse] = deriveDecoder[DeleteDeploymentResponse]
