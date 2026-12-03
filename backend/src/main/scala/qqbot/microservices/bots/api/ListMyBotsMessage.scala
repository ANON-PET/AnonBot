package qqbot.microservices.bots.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.apiTypes.ListMyBotsResponse
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.infrastructure.api.APIMessage

import java.sql.Connection

final case class ListMyBotsMessage(
  trustedUserId: UserId
) extends APIMessage[ListMyBotsResponse]:
  override def plan(connection: Connection): IO[ListMyBotsResponse] =
    BotProfileTable
      .listByOwner(connection, trustedUserId)
      .map(ListMyBotsResponse.apply)

object ListMyBotsMessage:
  given Encoder[ListMyBotsMessage] = deriveEncoder[ListMyBotsMessage]
  given Decoder[ListMyBotsMessage] = deriveDecoder[ListMyBotsMessage]
