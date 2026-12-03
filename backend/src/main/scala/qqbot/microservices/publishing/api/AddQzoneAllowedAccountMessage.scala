package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.microservices.publishing.objects.apiTypes.QzoneAccountResponse
import qqbot.microservices.publishing.tables.QzoneAllowedAccountTable.QzoneAllowedAccountTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class AddQzoneAllowedAccountMessage(trustedUserId: UserId, targetUin: OneBotUserId)
    extends APIMessage[QzoneAccountResponse]:
  override def plan(connection: Connection): IO[QzoneAccountResponse] =
    BotDeploymentTable.isOwnedOneBotAccount(connection, trustedUserId, targetUin)
      .flatMap(owned => IO.raiseWhen(owned)(BackendError.Validation("自己的 QQ 无需加入他人评论白名单"))) *>
      QzoneAllowedAccountTable.add(connection, trustedUserId, targetUin)
        .as(QzoneAccountResponse(targetUin))
