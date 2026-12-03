package qqbot.microservices.deployments.routes

import cats.effect.IO
import cats.effect.std.Queue
import cats.syntax.all.*
import fs2.{Pipe, Stream}
import org.http4s.Credentials
import org.http4s.dsl.io.*
import org.http4s.headers.Authorization
import org.http4s.server.websocket.WebSocketBuilder2
import org.http4s.websocket.WebSocketFrame
import org.http4s.{AuthScheme, Header, HttpRoutes, Request}
import org.slf4j.LoggerFactory
import org.typelevel.ci.CIString
import qqbot.infrastructure.database.DatabasePool
import qqbot.microservices.deployments.api.HandleOneBotEventMessage
import qqbot.microservices.deployments.objects.{
  BotDeployment,
  ConnectorAccessToken,
  ConnectorTokenHash,
  DeploymentErrorMessage,
  DeploymentStatus
}
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.microservices.deployments.utils.{
  ConnectorTokenHashing,
  OneBotEventDecoder
}

import javax.sql.DataSource

object OneBotWebSocketRoutes:
  private val logger = LoggerFactory.getLogger(getClass)

  private final case class AuthenticatedConnection(
    deployment: BotDeployment,
    tokenHash: ConnectorTokenHash
  )

  def routes(
    dataSource: DataSource,
    webSocketBuilder: WebSocketBuilder2[IO]
  ): HttpRoutes[IO] =
    HttpRoutes.of[IO] {
      case request @ GET -> Root / "connectors" / "onebot" / "v11" / "ws" =>
        authenticate(request, dataSource).flatMap {
          case Some(authenticated) =>
            for
              outgoing <- Queue.unbounded[IO, WebSocketFrame]
              _ <- updateStatus(
                dataSource,
                authenticated,
                DeploymentStatus.Running
              )
              response <- webSocketBuilder
                .withOnClose(
                  updateStatus(
                    dataSource,
                    authenticated,
                    DeploymentStatus.Stopped
                  )
                    .handleErrorWith(_ => IO.unit)
                )
                .build(
                  send = Stream.fromQueueUnterminated(outgoing),
                  receive = receiveFrames(dataSource, authenticated, outgoing)
                )
            yield response
          case None => Forbidden("Invalid OneBot connector credentials")
        }
    }

  private def authenticate(
    request: Request[IO],
    dataSource: DataSource
  ): IO[Option[AuthenticatedConnection]] =
    val parsedToken = bearerToken(request).flatMap(
      ConnectorAccessToken.fromString(_).toOption
    )
    parsedToken match
      case None => IO.pure(None)
      case Some(token) =>
        val tokenHash = ConnectorTokenHashing.sha256(token)
        DatabasePool.withConnection(dataSource) { connection =>
          BotDeploymentTable
            .findByConnectorTokenHash(connection, tokenHash)
            .map(
              _.filter(deployment => selfIdMatches(request, deployment))
                .map(AuthenticatedConnection(_, tokenHash))
            )
        }

  private def bearerToken(request: Request[IO]): Option[String] =
    request.headers.get[Authorization].flatMap {
      case Authorization(Credentials.Token(AuthScheme.Bearer, token)) =>
        Some(token)
      case _ => None
    }

  private def selfIdMatches(
    request: Request[IO],
    deployment: BotDeployment
  ): Boolean =
    val selfId = request.headers
      .get(CIString("X-Self-ID"))
      .map(_.head.value.trim)
    selfId.nonEmpty && selfId == deployment.externalBotId.map(_.value)

  private def receiveFrames(
    dataSource: DataSource,
    authenticated: AuthenticatedConnection,
    outgoing: Queue[IO, WebSocketFrame]
  ): Pipe[IO, WebSocketFrame, Unit] =
    _.evalMap {
      case WebSocketFrame.Text(raw, _) =>
        OneBotEventDecoder.decode(raw) match
          case Left(error) =>
            IO.delay(logger.warn(s"Ignored invalid OneBot event: $error"))
          case Right(None) => IO.unit
          case Right(Some(event)) =>
            DatabasePool.withConnection(dataSource) { connection =>
              BotDeploymentTable
                .findByConnectorTokenHash(connection, authenticated.tokenHash)
                .flatMap {
                  case Some(current)
                      if current.id == authenticated.deployment.id &&
                        current.status == DeploymentStatus.Running =>
                    BotDeploymentTable
                      .markEventReceivedIfConnectorTokenMatches(
                        connection,
                        current.id,
                        authenticated.tokenHash
                      )
                      .flatMap {
                        case true =>
                          HandleOneBotEventMessage(current, event).plan(connection)
                        case false => IO.pure(None)
                      }
                  case _ => IO.pure(None)
                }
            }.flatMap {
              case Some(action) =>
                outgoing.offer(WebSocketFrame.Text(action.value.noSpaces))
              case None => IO.unit
            }.handleErrorWith { problem =>
              val recordFailure = DatabasePool.withConnection(dataSource) { connection =>
                BotDeploymentTable
                  .recordConnectorErrorIfTokenMatches(
                    connection,
                    authenticated.deployment.id,
                    authenticated.tokenHash,
                    DeploymentErrorMessage.eventProcessingFailed
                  )
                  .void
              }.handleErrorWith(_ => IO.unit)

              IO.delay(
                logger.error(
                  s"OneBot event processing failed for deployment ${authenticated.deployment.id.value}",
                  problem
                )
              ) *> recordFailure
            }
      case _ => IO.unit
    }

  private def updateStatus(
    dataSource: DataSource,
    authenticated: AuthenticatedConnection,
    status: DeploymentStatus
  ): IO[Unit] =
    DatabasePool.withConnection(dataSource) { connection =>
      BotDeploymentTable
        .updateStatusIfConnectorTokenMatches(
          connection,
          authenticated.deployment.id,
          authenticated.tokenHash,
          status,
          None
        )
        .void
    }
