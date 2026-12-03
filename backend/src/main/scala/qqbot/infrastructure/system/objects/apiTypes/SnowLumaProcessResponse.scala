package qqbot.infrastructure.system.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}

final case class SnowLumaProcessResponse(managedProcessRunning: Boolean)
object SnowLumaProcessResponse:
  given Encoder[SnowLumaProcessResponse] = deriveEncoder[SnowLumaProcessResponse]
  given Decoder[SnowLumaProcessResponse] = deriveDecoder[SnowLumaProcessResponse]
