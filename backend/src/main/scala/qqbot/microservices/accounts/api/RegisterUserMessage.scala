package qqbot.microservices.accounts.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserRole
import qqbot.microservices.accounts.objects.{DisplayName, UserPassword, UserToken, Username}
import qqbot.microservices.accounts.objects.apiTypes.RegisterUserResponse
import qqbot.microservices.accounts.tables.UserAccountTable.UserAccountTable
import qqbot.microservices.accounts.tables.UserSessionTable.UserSessionTable
import qqbot.microservices.accounts.utils.{PasswordHashing, TokenHashing}
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.{BackendError, Timestamp}

import java.sql.Connection
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

final case class RegisterUserMessage(
  username: Username,
  displayName: DisplayName,
  password: UserPassword
) extends APIMessage[RegisterUserResponse]:
  override def plan(connection: Connection): IO[RegisterUserResponse] =
    for
      existing <- UserAccountTable.findByUsername(connection, username)
      _ <-
        if existing.nonEmpty then
          IO.raiseError(
            BackendError.Conflict(s"Username already exists: ${username.value}")
          )
        else IO.unit
      passwordMaterial <- PasswordHashing.create(password)
      (passwordSalt, passwordHash) = passwordMaterial
      user <- UserAccountTable.insert(
        connection,
        username,
        displayName,
        UserRole.Creator,
        passwordSalt,
        passwordHash
      )
      tokenAndExpiry <- IO.delay {
        val rawToken = UserToken(UUID.randomUUID().toString)
        val expiresAt = Timestamp.fromInstant(
          Instant.now().plus(7, ChronoUnit.DAYS)
        )
        (rawToken, expiresAt)
      }
      (token, expiresAt) = tokenAndExpiry
      tokenHash = TokenHashing.sha256(token)
      _ <- UserSessionTable.insert(connection, user.id, tokenHash, expiresAt)
    yield RegisterUserResponse(user, token)

object RegisterUserMessage:
  given Encoder[RegisterUserMessage] = deriveEncoder[RegisterUserMessage]
  given Decoder[RegisterUserMessage] = deriveDecoder[RegisterUserMessage]
