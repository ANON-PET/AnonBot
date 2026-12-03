package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.microservices.publishing.objects.QzoneCommentKind
import qqbot.microservices.publishing.tables.QzoneAllowedAccountTable.QzoneAllowedAccountTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class ValidateQzoneCommentTargetMessage(
  trustedUserId: UserId, kind: QzoneCommentKind, targetUin: OneBotUserId
) extends APIMessage[Unit]:
  override def plan(connection: Connection): IO[Unit] =
    BotDeploymentTable.isOwnedOneBotAccount(connection, trustedUserId, targetUin).flatMap { owned =>
      kind match
        case QzoneCommentKind.OwnReply =>
          IO.raiseUnless(owned)(BackendError.Validation("回复自己说说时，目标 QQ 必须属于当前用户的 Bot 部署"))
        case QzoneCommentKind.AllowedComment | QzoneCommentKind.AllowedReply =>
          IO.raiseWhen(owned)(BackendError.Validation("评论自己的说说请选择“回复自己说说下的评论”")) *>
            QzoneAllowedAccountTable.contains(connection, trustedUserId, targetUin)
              .flatMap(allowed => IO.raiseUnless(allowed)(
                BackendError.Conflict("目标 QQ 不在当前白名单中")
              ))
    }
