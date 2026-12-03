package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId

final case class QzoneRemoteCommentSummary(
  commentId: QzoneRemoteCommentId, authorUin: OneBotUserId,
  authorName: String, content: String
)
object QzoneRemoteCommentSummary:
  given Encoder[QzoneRemoteCommentSummary] = deriveEncoder[QzoneRemoteCommentSummary]
  given Decoder[QzoneRemoteCommentSummary] = deriveDecoder[QzoneRemoteCommentSummary]
