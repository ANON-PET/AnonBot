package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.QzoneCommentDraft

final case class CreateQzoneCommentResponse(comment: QzoneCommentDraft)
object CreateQzoneCommentResponse:
  given Encoder[CreateQzoneCommentResponse] = deriveEncoder[CreateQzoneCommentResponse]
  given Decoder[CreateQzoneCommentResponse] = deriveDecoder[CreateQzoneCommentResponse]
