package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.QzonePostDraft

final case class ApproveQzonePostResponse(post: QzonePostDraft)

object ApproveQzonePostResponse:
  given Encoder[ApproveQzonePostResponse] = deriveEncoder[ApproveQzonePostResponse]
  given Decoder[ApproveQzonePostResponse] = deriveDecoder[ApproveQzonePostResponse]
