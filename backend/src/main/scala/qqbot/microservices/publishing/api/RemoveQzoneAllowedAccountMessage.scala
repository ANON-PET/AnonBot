package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.publishing.objects.apiTypes.QzoneAccountResponse
import qqbot.microservices.publishing.tables.QzoneAllowedAccountTable.QzoneAllowedAccountTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class RemoveQzoneAllowedAccountMessage(trustedUserId: UserId, targetUin: OneBotUserId)
    extends APIMessage[QzoneAccountResponse]:
  override def plan(connection: Connection): IO[QzoneAccountResponse] =
    QzoneAllowedAccountTable.remove(connection, trustedUserId, targetUin)
      .flatMap(removed => IO.raiseUnless(removed)(BackendError.NotFound("QzoneAllowedAccount", targetUin.value.toString)))
      .as(QzoneAccountResponse(targetUin))
