package qqbot.microservices.publishing.api

import cats.effect.IO
import cats.syntax.all.*
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.publishing.SnowLumaQzoneClient
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.publishing.objects.QzoneCommentKind
import qqbot.microservices.publishing.objects.apiTypes.ListQzoneTargetPostsResponse
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class ListQzoneTargetPostsMessage(trustedUserId: UserId, targetUin: OneBotUserId)
    extends APIMessage[ListQzoneTargetPostsResponse]:
  override def plan(connection: Connection): IO[ListQzoneTargetPostsResponse] =
    SnowLumaQzoneClient.load.flatMap {
      case None => IO.raiseError(BackendError.Conflict("请先配置本机 SnowLuma 发布通道"))
      case Some(client) =>
        val kind = if targetUin == client.expectedAccount then QzoneCommentKind.OwnReply
          else QzoneCommentKind.AllowedComment
        ValidateQzoneCommentTargetMessage(trustedUserId, kind, targetUin).plan(connection) *>
          client.listPosts(targetUin).map(posts => ListQzoneTargetPostsResponse(targetUin, posts))
    }
