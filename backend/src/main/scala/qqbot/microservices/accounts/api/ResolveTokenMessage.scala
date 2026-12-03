package qqbot.microservices.accounts.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.accounts.objects.UserToken
import qqbot.microservices.accounts.tables.UserSessionTable.UserSessionTable
import qqbot.microservices.accounts.utils.TokenHashing
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class ResolveTokenMessage(
  token: UserToken
) extends APIMessage[UserId]:
  override def plan(connection: Connection): IO[UserId] =
    val tokenHash = TokenHashing.sha256(token)

    UserSessionTable
      .findActiveUserIdByTokenHash(connection, tokenHash)
      .flatMap(
        IO.fromOption(_)(
          BackendError.Unauthorized("Token is invalid or expired")
        )
      )

object ResolveTokenMessage:
  given Encoder[ResolveTokenMessage] = deriveEncoder[ResolveTokenMessage]
  given Decoder[ResolveTokenMessage] = deriveDecoder[ResolveTokenMessage]
