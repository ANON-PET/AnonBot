package qqbot.microservices.deployments.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.{ConnectorAccessToken, DeploymentId}

final case class ApplySnowLumaConfigRequest(
  deploymentId: DeploymentId,
  accessToken: ConnectorAccessToken
)

object ApplySnowLumaConfigRequest:
  given Encoder[ApplySnowLumaConfigRequest] = deriveEncoder[ApplySnowLumaConfigRequest]
  given Decoder[ApplySnowLumaConfigRequest] = deriveDecoder[ApplySnowLumaConfigRequest]
