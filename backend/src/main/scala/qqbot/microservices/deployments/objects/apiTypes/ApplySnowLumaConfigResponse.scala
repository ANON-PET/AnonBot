package qqbot.microservices.deployments.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}

final case class ApplySnowLumaConfigResponse(configured: Boolean)

object ApplySnowLumaConfigResponse:
  given Encoder[ApplySnowLumaConfigResponse] = deriveEncoder[ApplySnowLumaConfigResponse]
  given Decoder[ApplySnowLumaConfigResponse] = deriveDecoder[ApplySnowLumaConfigResponse]
