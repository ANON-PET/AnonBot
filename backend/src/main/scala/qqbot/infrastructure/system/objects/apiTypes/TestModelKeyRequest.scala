package qqbot.infrastructure.system.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.ModelKeyPurpose

final case class TestModelKeyRequest(purpose: ModelKeyPurpose)

object TestModelKeyRequest:
  given Encoder[TestModelKeyRequest] = deriveEncoder[TestModelKeyRequest]
  given Decoder[TestModelKeyRequest] = deriveDecoder[TestModelKeyRequest]
