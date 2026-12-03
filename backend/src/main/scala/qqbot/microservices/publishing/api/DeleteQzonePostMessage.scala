package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.publishing.objects.QzonePostId
import qqbot.microservices.publishing.objects.apiTypes.DeleteQzonePostResponse
import qqbot.microservices.publishing.tables.QzonePostTable.QzonePostTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class DeleteQzonePostMessage(
  trustedUserId: UserId,
  postId: QzonePostId
) extends APIMessage[DeleteQzonePostResponse]:
  override def plan(connection: Connection): IO[DeleteQzonePostResponse] =
    QzonePostTable.deleteUnpublished(connection, postId, trustedUserId)
      .flatMap { deleted =>
        if deleted then IO.pure(DeleteQzonePostResponse(postId))
        else IO.raiseError(BackendError.Conflict("草稿不存在或已经开始发送，不能删除"))
      }
