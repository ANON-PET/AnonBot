package qqbot.microservices.accounts.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.accounts.objects.apiTypes.GetCurrentUserResponse
import qqbot.microservices.accounts.tables.UserAccountTable.UserAccountTable
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class GetCurrentUserMessage(
  trustedUserId: UserId
) extends APIMessage[GetCurrentUserResponse]:
  override def plan(connection: Connection): IO[GetCurrentUserResponse] =
    UserAccountTable
      .findById(connection, trustedUserId)
      .flatMap(
        IO.fromOption(_)(
          BackendError.NotFound("UserAccount", trustedUserId.value.toString)
        )
      )
      .map(GetCurrentUserResponse.apply)

object GetCurrentUserMessage:
  given Encoder[GetCurrentUserMessage] = deriveEncoder[GetCurrentUserMessage]
  given Decoder[GetCurrentUserMessage] = deriveDecoder[GetCurrentUserMessage]
