package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.QzoneCommentDraftId

final case class QzoneCommentIdRequest(commentId: QzoneCommentDraftId)
object QzoneCommentIdRequest:
  given Encoder[QzoneCommentIdRequest] = deriveEncoder[QzoneCommentIdRequest]
  given Decoder[QzoneCommentIdRequest] = deriveDecoder[QzoneCommentIdRequest]
