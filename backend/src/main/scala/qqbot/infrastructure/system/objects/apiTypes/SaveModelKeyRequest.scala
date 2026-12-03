package qqbot.infrastructure.system.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.model.ModelApiKey
import qqbot.microservices.accounts.objects.ModelKeyPurpose

final case class SaveModelKeyRequest(purpose: ModelKeyPurpose, apiKey: ModelApiKey)

object SaveModelKeyRequest:
  given Encoder[SaveModelKeyRequest] = deriveEncoder[SaveModelKeyRequest]
  given Decoder[SaveModelKeyRequest] = deriveDecoder[SaveModelKeyRequest]
