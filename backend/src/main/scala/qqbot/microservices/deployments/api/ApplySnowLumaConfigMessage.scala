package qqbot.microservices.deployments.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.system.SnowLumaOneBotConfigWriter
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.deployments.objects.{ChatPlatform, ConnectorAccessToken, ConnectorWebSocketUrl, DeploymentId}
import qqbot.microservices.deployments.objects.apiTypes.ApplySnowLumaConfigResponse
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.microservices.deployments.utils.ConnectorTokenHashing
import qqbot.shared.model.BackendError

import java.sql.Connection
import scala.util.Try

final case class ApplySnowLumaConfigMessage(
  trustedUserId: UserId,
  deploymentId: DeploymentId,
  accessToken: ConnectorAccessToken
) extends APIMessage[ApplySnowLumaConfigResponse]:
  override def plan(connection: Connection): IO[ApplySnowLumaConfigResponse] =
    for
      deployment <- BotDeploymentTable.findById(connection, deploymentId).flatMap(
        IO.fromOption(_)(BackendError.NotFound("BotDeployment", deploymentId.value.toString))
      )
      bot <- BotProfileTable.findById(connection, deployment.botId).flatMap(
        IO.fromOption(_)(BackendError.NotFound("BotProfile", deployment.botId.value.toString))
      )
      _ <- IO.raiseUnless(bot.ownerId == trustedUserId)(
        BackendError.Forbidden("Only the Bot owner can configure SnowLuma")
      )
      _ <- IO.raiseUnless(deployment.platform == ChatPlatform.OneBotV11)(
        BackendError.Validation("Only OneBot deployments have SnowLuma configuration")
      )
      validToken <- BotDeploymentTable.findByConnectorTokenHash(
        connection,
        ConnectorTokenHashing.sha256(accessToken)
      )
      _ <- IO.raiseUnless(validToken.exists(_.id == deploymentId))(
        BackendError.Conflict("一次性连接令牌已失效，请重新生成连接配置")
      )
      account <- IO.fromEither(
        deployment.externalBotId
          .toRight(BackendError.Validation("SnowLuma deployment requires a QQ account"))
          .flatMap(id =>
            Try(id.value.toLong).toEither
              .left.map(_ => BackendError.Validation("SnowLuma QQ ID must be numeric"))
              .flatMap(value => OneBotUserId.fromLong(value).left.map(BackendError.Validation.apply))
          )
      )
      _ <- SnowLumaOneBotConfigWriter.write(account, accessToken, ConnectorWebSocketUrl.localDefault)
    yield ApplySnowLumaConfigResponse(configured = true)
