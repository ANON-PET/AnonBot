package qqbot.microservices.accounts.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.{UserPassword, UserToken, Username}
import qqbot.microservices.accounts.objects.apiTypes.LoginUserResponse
import qqbot.microservices.accounts.tables.UserAccountTable.UserAccountTable
import qqbot.microservices.accounts.tables.UserSessionTable.UserSessionTable
import qqbot.microservices.accounts.utils.{PasswordHashing, TokenHashing}
import qqbot.shared.model.{BackendError, Timestamp}

import java.sql.Connection
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

final case class LoginUserMessage(
  username: Username,
  password: UserPassword
) extends APIMessage[LoginUserResponse]:
  override def plan(connection: Connection): IO[LoginUserResponse] =
    for
      credentials <- UserAccountTable
        .findCredentialsByUsername(connection, username)
        .flatMap(
          IO.fromOption(_)(BackendError.Unauthorized("Invalid username or password"))
        )
      passwordMatches <- PasswordHashing.matches(
        password,
        credentials.passwordSalt,
        credentials.passwordHash
      )
      _ <-
        if passwordMatches then IO.unit
        else IO.raiseError(BackendError.Unauthorized("Invalid username or password"))
      tokenAndExpiry <- IO.delay {
        val rawToken = UserToken(UUID.randomUUID().toString)
        val expiresAt = Timestamp.fromInstant(
          Instant.now().plus(7, ChronoUnit.DAYS)
        )
        (rawToken, expiresAt)
      }
      (token, expiresAt) = tokenAndExpiry
      tokenHash = TokenHashing.sha256(token)
      _ <- UserSessionTable.insert(connection, credentials.user.id, tokenHash, expiresAt)
    yield LoginUserResponse(credentials.user, token)

object LoginUserMessage:
  given Encoder[LoginUserMessage] = deriveEncoder[LoginUserMessage]
  given Decoder[LoginUserMessage] = deriveDecoder[LoginUserMessage]
