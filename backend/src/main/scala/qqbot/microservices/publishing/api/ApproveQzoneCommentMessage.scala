package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.publishing.objects.QzoneCommentDraftId
import qqbot.microservices.publishing.objects.apiTypes.ApproveQzoneCommentResponse
import qqbot.microservices.publishing.tables.QzoneCommentTable.QzoneCommentTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class ApproveQzoneCommentMessage(trustedUserId: UserId, commentId: QzoneCommentDraftId)
    extends APIMessage[ApproveQzoneCommentResponse]:
  override def plan(connection: Connection): IO[ApproveQzoneCommentResponse] =
    for
      draft <- QzoneCommentTable.find(connection, commentId, trustedUserId)
        .flatMap(IO.fromOption(_)(BackendError.Conflict("草稿不存在或已经确认")))
      _ <- ValidateQzoneCommentTargetMessage(trustedUserId, draft.kind, draft.targetUin).plan(connection)
      approved <- QzoneCommentTable.approve(connection, commentId, trustedUserId)
        .flatMap(IO.fromOption(_)(BackendError.Conflict("草稿已确认，不能重复操作")))
    yield ApproveQzoneCommentResponse(approved)
