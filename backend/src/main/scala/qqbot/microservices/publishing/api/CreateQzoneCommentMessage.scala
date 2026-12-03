package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.publishing.objects.*
import qqbot.microservices.publishing.objects.apiTypes.CreateQzoneCommentResponse
import qqbot.microservices.publishing.tables.QzoneCommentTable.QzoneCommentTable
import qqbot.shared.model.{BackendError, Timestamp}
import java.sql.Connection

final case class CreateQzoneCommentMessage(
  trustedUserId: UserId, kind: QzoneCommentKind, targetUin: OneBotUserId,
  postId: QzoneRemotePostId, parentCommentId: Option[QzoneRemoteCommentId],
  parentAuthorUin: Option[OneBotUserId], content: QzoneCommentContent,
  scheduledAt: Timestamp
) extends APIMessage[CreateQzoneCommentResponse]:
  override def plan(connection: Connection): IO[CreateQzoneCommentResponse] =
    val validParent = kind match
      case QzoneCommentKind.AllowedComment => parentCommentId.isEmpty && parentAuthorUin.isEmpty
      case QzoneCommentKind.OwnReply | QzoneCommentKind.AllowedReply =>
        parentCommentId.nonEmpty && parentAuthorUin.nonEmpty
    for
      _ <- IO.raiseUnless(validParent)(BackendError.Validation("回复需同时指定一级评论 ID 和评论者 QQ；普通评论不能指定父评论"))
      _ <- ValidateQzoneCommentTargetMessage(trustedUserId, kind, targetUin).plan(connection)
      draft <- QzoneCommentTable.insert(connection, trustedUserId, kind, targetUin,
        postId, parentCommentId, parentAuthorUin, content, scheduledAt)
    yield CreateQzoneCommentResponse(draft)
