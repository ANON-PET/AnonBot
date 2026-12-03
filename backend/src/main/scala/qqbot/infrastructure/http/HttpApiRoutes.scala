package qqbot.infrastructure.http

import cats.effect.IO
import cats.syntax.all.*
import io.circe.{Json, parser}
import io.circe.syntax.*
import org.http4s.Credentials
import org.http4s.circe.CirceEntityCodec.*
import org.http4s.dsl.io.*
import org.http4s.headers.Authorization
import org.http4s.{AuthScheme, HttpRoutes, Request, Response, Status}
import org.http4s.server.websocket.WebSocketBuilder2
import qqbot.infrastructure.database.DatabasePool
import qqbot.infrastructure.routing.APIMessageRouter
import qqbot.shared.model.BackendError
import qqbot.microservices.deployments.routes.OneBotWebSocketRoutes

import javax.sql.DataSource

object HttpApiRoutes:
  def routes(
    dataSource: DataSource,
    webSocketBuilder: WebSocketBuilder2[IO]
  ): HttpRoutes[IO] =
    OneBotWebSocketRoutes.routes(dataSource, webSocketBuilder) <+>
      HttpRoutes.of[IO] {
      case GET -> Root / "health" =>
        Ok(Json.obj("status" -> Json.fromString("ok")))

      case request @ POST -> Root / "api" / apiName =>
        val action =
          for
            payload <- decodePayload(request)
            response <- DatabasePool.withConnection(dataSource) { connection =>
              APIMessageRouter.execute(
                apiName = apiName,
                payload = payload,
                token = bearerToken(request),
                connection = connection
              )
            }
          yield response

        action.attempt.flatMap {
          case Right(response) => Ok(response)
          case Left(error)     => errorResponse(error)
        }
      }

  private def decodePayload(request: Request[IO]): IO[Json] =
    request.bodyText.compile.string.flatMap { rawBody =>
      if rawBody.trim.isEmpty then IO.pure(Json.obj())
      else
        IO.fromEither(
          parser
            .parse(rawBody)
            .left
            .map(error => BackendError.Validation(error.message))
        )
    }

  private def bearerToken(request: Request[IO]): Option[String] =
    request.headers.get[Authorization].flatMap {
      case Authorization(Credentials.Token(AuthScheme.Bearer, token)) =>
        Some(token)
      case _ => None
    }

  private def errorResponse(error: Throwable): IO[Response[IO]] =
    val (status, body) =
      error match
        case BackendError.Validation(details) =>
          Status.BadRequest -> ApiErrorResponse(
            ApiErrorCode.Validation,
            details
          )
        case BackendError.NotFound(resourceType, resourceId) =>
          Status.NotFound -> ApiErrorResponse(
            ApiErrorCode.NotFound,
            s"$resourceType not found: $resourceId"
          )
        case BackendError.Conflict(details) =>
          Status.Conflict -> ApiErrorResponse(ApiErrorCode.Conflict, details)
        case BackendError.Unauthorized(details) =>
          Status.Unauthorized -> ApiErrorResponse(
            ApiErrorCode.Unauthorized,
            details
          )
        case BackendError.Forbidden(details) =>
          Status.Forbidden -> ApiErrorResponse(ApiErrorCode.Forbidden, details)
        case BackendError.UnknownAPI(apiName) =>
          Status.NotFound -> ApiErrorResponse(
            ApiErrorCode.UnknownApi,
            s"Unknown API: $apiName"
          )
        case _ =>
          Status.InternalServerError -> ApiErrorResponse(
            ApiErrorCode.Internal,
            "Internal server error"
          )

    Response[IO](status = status).withEntity(body.asJson).pure[IO]
