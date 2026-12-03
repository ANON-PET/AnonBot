package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.publishing.objects.QzonePostId
import qqbot.microservices.publishing.objects.apiTypes.ApproveQzonePostResponse
import qqbot.microservices.publishing.tables.QzonePostTable.QzonePostTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class ApproveQzonePostMessage(
  trustedUserId: UserId,
  postId: QzonePostId
) extends APIMessage[ApproveQzonePostResponse]:
  override def plan(connection: Connection): IO[ApproveQzonePostResponse] =
    QzonePostTable.approve(connection, postId, trustedUserId)
      .flatMap(post => IO.fromOption(post)(
        BackendError.Conflict("草稿不存在或已经确认，不能重复发布")
      ))
      .map(ApproveQzonePostResponse.apply)
