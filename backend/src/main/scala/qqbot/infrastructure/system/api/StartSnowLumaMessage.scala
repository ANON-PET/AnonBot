package qqbot.infrastructure.system.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.system.SnowLumaProcessManager
import qqbot.infrastructure.system.objects.apiTypes.SnowLumaProcessResponse
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class StartSnowLumaMessage(trustedUserId: UserId) extends APIMessage[SnowLumaProcessResponse]:
  override def plan(connection: Connection): IO[SnowLumaProcessResponse] =
    BotDeploymentTable.hasOwnedOneBotDeployment(connection, trustedUserId)
      .flatMap(owns => IO.raiseUnless(owns)(BackendError.Forbidden("先为自己的 Bot 创建 SnowLuma 部署"))) *>
      SnowLumaProcessManager.start(trustedUserId).map(SnowLumaProcessResponse.apply)
