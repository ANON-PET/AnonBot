package qqbot.microservices.deployments.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.DeploymentId

final case class DeleteDeploymentRequest(deploymentId: DeploymentId)

object DeleteDeploymentRequest:
  given Encoder[DeleteDeploymentRequest] = deriveEncoder[DeleteDeploymentRequest]
  given Decoder[DeleteDeploymentRequest] = deriveDecoder[DeleteDeploymentRequest]
