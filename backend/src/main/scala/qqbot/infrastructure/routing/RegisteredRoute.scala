package qqbot.infrastructure.routing

import cats.effect.IO
import io.circe.syntax.*
import io.circe.{Decoder, Encoder, Json}
import qqbot.microservices.accounts.api.ResolveTokenMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.accounts.objects.UserToken
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.database.DatabaseTransaction
import qqbot.shared.model.BackendError

import java.sql.Connection

sealed trait RegisteredRoute:
  def apiName: String

  def execute(
    payload: Json,
    token: Option[String],
    connection: Connection
  ): IO[Json]

final case class PublicRoute[Request, Response](
  messageClass: Class[?],
  runMessage: (Request, Connection) => IO[Response]
)(using requestDecoder: Decoder[Request], responseEncoder: Encoder[Response])
    extends RegisteredRoute:
  override val apiName: String = APIName.fromMessageClass(messageClass)

  override def execute(
    payload: Json,
    _token: Option[String],
    connection: Connection
  ): IO[Json] =
    DatabaseTransaction.run(connection)(
      decode[Request](payload)
        .flatMap(request => runMessage(request, connection))
        .map(_.asJson)
    )

final case class PublicNoRequestRoute[Response](
  messageClass: Class[?],
  buildMessage: () => APIMessage[Response]
)(using responseEncoder: Encoder[Response]) extends RegisteredRoute:
  override val apiName: String = APIName.fromMessageClass(messageClass)

  override def execute(
    _payload: Json,
    _token: Option[String],
    connection: Connection
  ): IO[Json] =
    DatabaseTransaction.run(connection)(
      buildMessage()
        .plan(connection)
        .map(_.asJson)
    )

final case class AuthenticatedRoute[ExternalRequest, Response](
  messageClass: Class[?],
  buildMessage: (UserId, ExternalRequest) => APIMessage[Response]
)(using requestDecoder: Decoder[ExternalRequest], responseEncoder: Encoder[Response])
    extends RegisteredRoute:
  override val apiName: String = APIName.fromMessageClass(messageClass)

  override def execute(
    payload: Json,
    token: Option[String],
    connection: Connection
  ): IO[Json] =
    DatabaseTransaction.run(connection) {
      for
        trustedUserId <- resolveToken(token, connection)
        request <- decode[ExternalRequest](payload)
        response <- buildMessage(trustedUserId, request).plan(connection)
      yield response.asJson
    }

final case class AuthenticatedNoRequestRoute[Response](
  messageClass: Class[?],
  buildMessage: UserId => APIMessage[Response]
)(using responseEncoder: Encoder[Response]) extends RegisteredRoute:
  override val apiName: String = APIName.fromMessageClass(messageClass)

  override def execute(
    _payload: Json,
    token: Option[String],
    connection: Connection
  ): IO[Json] =
    DatabaseTransaction.run(connection)(
      resolveToken(token, connection)
        .flatMap(trustedUserId => buildMessage(trustedUserId).plan(connection))
        .map(_.asJson)
    )

private def decode[Request](payload: Json)(using
  decoder: Decoder[Request]
): IO[Request] =
  IO.fromEither(
    payload
      .as[Request]
      .left
      .map(error => BackendError.Validation(error.getMessage))
  )

private def resolveToken(
  token: Option[String],
  connection: Connection
): IO[UserId] =
  token match
    case Some(rawToken) =>
      IO.fromEither(
        UserToken
          .fromString(rawToken)
          .left
          .map(BackendError.Unauthorized.apply)
      ).flatMap(token => ResolveTokenMessage(token).plan(connection))
    case None =>
      IO.raiseError(BackendError.Unauthorized("A user token is required"))

