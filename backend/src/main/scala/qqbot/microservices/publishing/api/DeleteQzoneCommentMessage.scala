package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.publishing.objects.QzoneCommentDraftId
import qqbot.microservices.publishing.objects.apiTypes.DeleteQzoneCommentResponse
import qqbot.microservices.publishing.tables.QzoneCommentTable.QzoneCommentTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class DeleteQzoneCommentMessage(trustedUserId: UserId, commentId: QzoneCommentDraftId)
    extends APIMessage[DeleteQzoneCommentResponse]:
  override def plan(connection: Connection): IO[DeleteQzoneCommentResponse] =
    QzoneCommentTable.delete(connection, commentId, trustedUserId)
      .flatMap(deleted => IO.raiseUnless(deleted)(BackendError.Conflict("只能删除未发布的评论草稿")))
      .as(DeleteQzoneCommentResponse(commentId))
