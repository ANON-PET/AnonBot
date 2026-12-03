package qqbot.infrastructure.system.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.ModelKeyPurpose

final case class TestModelKeyResponse(purpose: ModelKeyPurpose, available: Boolean, detail: String)

object TestModelKeyResponse:
  given Encoder[TestModelKeyResponse] = deriveEncoder[TestModelKeyResponse]
  given Decoder[TestModelKeyResponse] = deriveDecoder[TestModelKeyResponse]
