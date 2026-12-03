package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.QzoneCommentDraft

final case class ApproveQzoneCommentResponse(comment: QzoneCommentDraft)
object ApproveQzoneCommentResponse:
  given Encoder[ApproveQzoneCommentResponse] = deriveEncoder[ApproveQzoneCommentResponse]
  given Decoder[ApproveQzoneCommentResponse] = deriveDecoder[ApproveQzoneCommentResponse]
