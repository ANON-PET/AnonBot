package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.shared.model.Timestamp

final case class QzonePostDraft(
  id: QzonePostId,
  ownerId: UserId,
  content: QzonePostContent,
  visibility: QzoneVisibility,
  scheduledAt: Timestamp,
  status: QzonePostStatus,
  remoteTid: Option[QzoneRemotePostId],
  failureReason: Option[String],
  createdAt: Timestamp
)

object QzonePostDraft:
  given Encoder[QzonePostDraft] = deriveEncoder[QzonePostDraft]
  given Decoder[QzonePostDraft] = deriveDecoder[QzonePostDraft]
