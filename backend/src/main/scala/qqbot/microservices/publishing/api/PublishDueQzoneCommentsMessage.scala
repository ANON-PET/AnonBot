package qqbot.microservices.publishing.api

import cats.effect.IO
import cats.syntax.all.*
import qqbot.infrastructure.api.NoRequestMessage
import qqbot.infrastructure.publishing.SnowLumaQzoneClient
import qqbot.microservices.publishing.objects.{QzoneCommentDraft, QzoneCommentKind}
import qqbot.microservices.publishing.tables.QzoneCommentTable.QzoneCommentTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class PublishDueQzoneCommentsMessage() extends NoRequestMessage[Unit]:
  override def plan(connection: Connection): IO[Unit] =
    SnowLumaQzoneClient.load.flatMap {
      case None => IO.unit
      case Some(client) =>
        QzoneCommentTable.markInterrupted(connection) *>
          QzoneCommentTable.claimDue(connection)
            .flatMap(_.traverse_(publishOne(connection, client)))
    }

  private def publishOne(connection: Connection, client: SnowLumaQzoneClient)
    (draft: QzoneCommentDraft): IO[Unit] =
    (for
      _ <- ValidateQzoneCommentTargetMessage(draft.ownerId, draft.kind, draft.targetUin).plan(connection)
      _ <- ValidateQzonePublisherMessage(draft.ownerId).plan(connection)
      _ <- IO.raiseUnless((draft.kind == QzoneCommentKind.OwnReply) ==
        (draft.targetUin == client.expectedAccount))(BackendError.Conflict("发布账号与评论目标不匹配"))
      detail <- client.getPostDetail(draft.targetUin, draft.postId)
      _ <- IO.raiseUnless(draft.parentCommentId.forall { parentId =>
        detail._2.exists(comment => comment.commentId == parentId &&
          draft.parentAuthorUin.contains(comment.authorUin))
      })(BackendError.Conflict("目标评论不存在或作者已变化"))
      remoteId <- client.comment(draft)
    yield remoteId).attempt.flatMap {
      case Right(remoteId) => QzoneCommentTable.markPublished(connection, draft.id, remoteId).void
      case Left(_) => QzoneCommentTable.markFailed(connection, draft.id,
        "发送未确认或目标不再允许；先去 QQ 空间核对，不会自动重试").void
    }
