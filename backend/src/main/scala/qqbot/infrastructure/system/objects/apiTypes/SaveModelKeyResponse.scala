package qqbot.infrastructure.system.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.ModelKeyPurpose

final case class SaveModelKeyResponse(purpose: ModelKeyPurpose, configured: Boolean)

object SaveModelKeyResponse:
  given Encoder[SaveModelKeyResponse] = deriveEncoder[SaveModelKeyResponse]
  given Decoder[SaveModelKeyResponse] = deriveDecoder[SaveModelKeyResponse]
