package qqbot.microservices.deployments.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.deployments.objects.{
  ChatPlatform,
  ConnectorWebSocketUrl,
  DeploymentId
}
import qqbot.microservices.deployments.objects.apiTypes.{
  OneBotDeploymentSetup,
  RegenerateOneBotSetupResponse
}
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.microservices.deployments.utils.ConnectorTokenHashing
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class RegenerateOneBotSetupMessage(
  trustedUserId: UserId,
  deploymentId: DeploymentId
) extends APIMessage[RegenerateOneBotSetupResponse]:
  override def plan(connection: Connection): IO[RegenerateOneBotSetupResponse] =
    for
      existing <- BotDeploymentTable.findById(connection, deploymentId).flatMap(
        IO.fromOption(_)(
          BackendError.NotFound("BotDeployment", deploymentId.value.toString)
        )
      )
      bot <- BotProfileTable.findById(connection, existing.botId).flatMap(
        IO.fromOption(_)(
          BackendError.NotFound("BotProfile", existing.botId.value.toString)
        )
      )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else
          IO.raiseError(
            BackendError.Forbidden("Only the Bot owner can regenerate connector setup")
          )
      _ <-
        if existing.platform == ChatPlatform.OneBotV11 then IO.unit
        else
          IO.raiseError(
            BackendError.Validation("Only OneBot deployments have SnowLuma setup")
          )
      token <- IO.delay(ConnectorTokenHashing.generate())
      deployment <- BotDeploymentTable
        .replaceConnectorToken(
          connection,
          deploymentId,
          ConnectorTokenHashing.sha256(token)
        )
        .flatMap(
          IO.fromOption(_)(
            BackendError.NotFound("BotDeployment", deploymentId.value.toString)
          )
        )
      setup = OneBotDeploymentSetup(
        deploymentId = deployment.id,
        webSocketUrl = ConnectorWebSocketUrl.localDefault,
        accessToken = token,
        privateMessagesEnabled = true,
        groupMessagesEnabled = false
      )
    yield RegenerateOneBotSetupResponse(deployment, setup)

object RegenerateOneBotSetupMessage:
  given Encoder[RegenerateOneBotSetupMessage] = deriveEncoder[RegenerateOneBotSetupMessage]
  given Decoder[RegenerateOneBotSetupMessage] = deriveDecoder[RegenerateOneBotSetupMessage]
