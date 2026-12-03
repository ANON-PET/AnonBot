package qqbot.microservices.deployments.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.deployments.objects.DeploymentId
import qqbot.microservices.deployments.objects.apiTypes.DeleteDeploymentResponse
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class DeleteDeploymentMessage(
  trustedUserId: UserId,
  deploymentId: DeploymentId
) extends APIMessage[DeleteDeploymentResponse]:
  override def plan(connection: Connection): IO[DeleteDeploymentResponse] =
    for
      deployment <- BotDeploymentTable.findById(connection, deploymentId).flatMap(
        IO.fromOption(_)(
          BackendError.NotFound("BotDeployment", deploymentId.value.toString)
        )
      )
      bot <- BotProfileTable.findById(connection, deployment.botId).flatMap(
        IO.fromOption(_)(
          BackendError.NotFound("BotProfile", deployment.botId.value.toString)
        )
      )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else IO.raiseError(BackendError.Forbidden("Only the Bot owner can delete deployments"))
      deleted <- BotDeploymentTable.deleteById(connection, deploymentId)
      _ <-
        if deleted then IO.unit
        else
          IO.raiseError(
            BackendError.NotFound("BotDeployment", deploymentId.value.toString)
          )
    yield DeleteDeploymentResponse(deploymentId)

object DeleteDeploymentMessage:
  given Encoder[DeleteDeploymentMessage] = deriveEncoder[DeleteDeploymentMessage]
  given Decoder[DeleteDeploymentMessage] = deriveDecoder[DeleteDeploymentMessage]
