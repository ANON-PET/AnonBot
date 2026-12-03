package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.QzonePostDraft

final case class CreateQzonePostResponse(post: QzonePostDraft)

object CreateQzonePostResponse:
  given Encoder[CreateQzonePostResponse] = deriveEncoder[CreateQzonePostResponse]
  given Decoder[CreateQzonePostResponse] = deriveDecoder[CreateQzonePostResponse]
