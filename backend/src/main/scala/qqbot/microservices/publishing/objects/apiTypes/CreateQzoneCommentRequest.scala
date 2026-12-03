package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.publishing.objects.*
import qqbot.shared.model.Timestamp

final case class CreateQzoneCommentRequest(
  kind: QzoneCommentKind,
  targetUin: OneBotUserId,
  postId: QzoneRemotePostId,
  parentCommentId: Option[QzoneRemoteCommentId],
  parentAuthorUin: Option[OneBotUserId],
  content: QzoneCommentContent,
  scheduledAt: Timestamp
)
object CreateQzoneCommentRequest:
  given Encoder[CreateQzoneCommentRequest] = deriveEncoder[CreateQzoneCommentRequest]
  given Decoder[CreateQzoneCommentRequest] = deriveDecoder[CreateQzoneCommentRequest]
