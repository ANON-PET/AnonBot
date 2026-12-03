package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.QzoneCommentDraftId

final case class DeleteQzoneCommentResponse(deletedCommentId: QzoneCommentDraftId)
object DeleteQzoneCommentResponse:
  given Encoder[DeleteQzoneCommentResponse] = deriveEncoder[DeleteQzoneCommentResponse]
  given Decoder[DeleteQzoneCommentResponse] = deriveDecoder[DeleteQzoneCommentResponse]
