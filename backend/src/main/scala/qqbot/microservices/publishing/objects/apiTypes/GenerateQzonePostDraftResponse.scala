package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.QzonePostContent

final case class GenerateQzonePostDraftResponse(content: QzonePostContent)

object GenerateQzonePostDraftResponse:
  given Encoder[GenerateQzonePostDraftResponse] = deriveEncoder[GenerateQzonePostDraftResponse]
  given Decoder[GenerateQzonePostDraftResponse] = deriveDecoder[GenerateQzonePostDraftResponse]
