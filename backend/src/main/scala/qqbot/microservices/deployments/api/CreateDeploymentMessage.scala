package qqbot.microservices.deployments.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotStatus
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.deployments.objects.apiTypes.CreateDeploymentResponse
import qqbot.microservices.deployments.objects.apiTypes.OneBotDeploymentSetup
import qqbot.microservices.deployments.objects.ChatPlatform
import qqbot.microservices.deployments.objects.ConnectorWebSocketUrl
import qqbot.microservices.deployments.objects.DeploymentStatus
import qqbot.microservices.deployments.objects.ExternalBotId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.microservices.deployments.utils.ConnectorTokenHashing
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.BackendError

import java.sql.Connection
import scala.util.Try

final case class CreateDeploymentMessage(
  trustedUserId: UserId,
  botId: BotId,
  platform: ChatPlatform,
  externalBotId: Option[ExternalBotId],
  authorizedRequesterId: Option[OneBotUserId]
) extends APIMessage[CreateDeploymentResponse]:
  override def plan(connection: Connection): IO[CreateDeploymentResponse] =
    for
      bot <- BotProfileTable
        .findById(connection, botId)
        .flatMap(
          IO.fromOption(_)(
            BackendError.NotFound("BotProfile", botId.value.toString)
          )
        )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else
          IO.raiseError(
            BackendError.Forbidden("Only the Bot owner can create deployments")
          )
      _ <-
        if bot.status == BotStatus.Draft then
          IO.raiseError(
            BackendError.Conflict(
              "Complete the Bot persona before creating a deployment"
            )
          )
        else IO.unit
      _ <- IO.fromEither(
        validateExternalIdentity(platform, externalBotId, authorizedRequesterId)
      )
      existing <- BotDeploymentTable.findByBotIdAndPlatform(
        connection,
        botId,
        platform
      )
      _ <-
        if existing.isEmpty then IO.unit
        else
          IO.raiseError(
            BackendError.Conflict(
              s"Deployment already exists for ${ChatPlatform.toString(platform)}"
            )
          )
      externalBinding <- externalBotId match
        case Some(id) =>
          BotDeploymentTable.findByPlatformAndExternalBotId(
            connection,
            platform,
            id
          )
        case None => IO.pure(None)
      _ <-
        if externalBinding.isEmpty then IO.unit
        else
          IO.raiseError(
            BackendError.Conflict(
              "External Bot ID is already bound to another deployment"
            )
          )
      connectorToken <- IO.delay(
        Option.when(platform == ChatPlatform.OneBotV11)(
          ConnectorTokenHashing.generate()
        )
      )
      deployment <- BotDeploymentTable.insert(
        connection,
        botId,
        platform,
        externalBotId,
        authorizedRequesterId,
        DeploymentStatus.Pending,
        connectorToken.map(ConnectorTokenHashing.sha256)
      )
      oneBotSetup = connectorToken.map(token =>
        OneBotDeploymentSetup(
          deploymentId = deployment.id,
          webSocketUrl = ConnectorWebSocketUrl.localDefault,
          accessToken = token,
          privateMessagesEnabled = true,
          groupMessagesEnabled = false
        )
      )
    yield CreateDeploymentResponse(deployment, oneBotSetup)

  private def validateExternalIdentity(
    platform: ChatPlatform,
    externalBotId: Option[ExternalBotId],
    authorizedRequesterId: Option[OneBotUserId]
  ): Either[BackendError, Unit] =
    (platform, externalBotId, authorizedRequesterId) match
      case (ChatPlatform.WebSandbox, None, None) => Right(())
      case (ChatPlatform.WebSandbox, _, _) =>
        Left(
          BackendError.Validation(
            "Web sandbox deployment must not contain external QQ identities"
          )
        )
      case (ChatPlatform.QQOfficialBot, Some(_), None) => Right(())
      case (ChatPlatform.QQOfficialBot, _, Some(_)) =>
        Left(
          BackendError.Validation(
            "Authorized requester ID is only supported by OneBot deployments"
          )
        )
      case (ChatPlatform.OneBotV11, Some(id), Some(_)) =>
        Try(id.value.toLong).toEither
          .left.map(_ => BackendError.Validation("SnowLuma QQ ID must be numeric"))
          .flatMap(value =>
            OneBotUserId.fromLong(value)
              .left.map(BackendError.Validation.apply)
          )
          .map(_ => ())
      case (ChatPlatform.OneBotV11, Some(_), None) =>
        Left(
          BackendError.Validation(
            "SnowLuma deployment requires an authorized requester QQ ID"
          )
        )
      case (ChatPlatform.QQOfficialBot, None, None) |
          (ChatPlatform.OneBotV11, None, _) =>
        Left(
          BackendError.Validation(
            "QQ deployment requires an external Bot ID"
          )
        )

object CreateDeploymentMessage:
  given Encoder[CreateDeploymentMessage] = deriveEncoder[CreateDeploymentMessage]
  given Decoder[CreateDeploymentMessage] = deriveDecoder[CreateDeploymentMessage]
