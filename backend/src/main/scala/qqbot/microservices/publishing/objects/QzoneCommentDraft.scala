package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.shared.model.Timestamp

final case class QzoneCommentDraft(
  id: QzoneCommentDraftId,
  ownerId: UserId,
  kind: QzoneCommentKind,
  targetUin: OneBotUserId,
  postId: QzoneRemotePostId,
  parentCommentId: Option[QzoneRemoteCommentId],
  parentAuthorUin: Option[OneBotUserId],
  content: QzoneCommentContent,
  scheduledAt: Timestamp,
  status: QzoneCommentStatus,
  remoteCommentId: Option[QzoneRemoteCommentId],
  failureReason: Option[String],
  createdAt: Timestamp
)
object QzoneCommentDraft:
  given Encoder[QzoneCommentDraft] = deriveEncoder[QzoneCommentDraft]
  given Decoder[QzoneCommentDraft] = deriveDecoder[QzoneCommentDraft]
