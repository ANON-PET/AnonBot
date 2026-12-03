package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.publishing.SnowLumaQzoneClient
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class ValidateQzonePublisherMessage(trustedUserId: UserId)
    extends APIMessage[SnowLumaQzoneClient]:
  override def plan(connection: Connection): IO[SnowLumaQzoneClient] =
    SnowLumaQzoneClient.load.flatMap {
      case None => IO.raiseError(BackendError.Conflict("请先配置本机 SnowLuma 发布通道"))
      case Some(client) =>
        BotDeploymentTable.isOwnedOneBotAccount(connection, trustedUserId, client.expectedAccount)
          .flatMap(owns => IO.raiseUnless(owns)(BackendError.Forbidden(
            "当前账号没有绑定这个 SnowLuma QQ；先在部署页创建对应 Bot 部署"
          )))
          .as(client)
    }
