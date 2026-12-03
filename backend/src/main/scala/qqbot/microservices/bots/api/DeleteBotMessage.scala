package qqbot.microservices.bots.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.objects.apiTypes.DeleteBotResponse
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class DeleteBotMessage(
  trustedUserId: UserId,
  botId: BotId
) extends APIMessage[DeleteBotResponse]:
  override def plan(connection: Connection): IO[DeleteBotResponse] =
    BotProfileTable.deleteByIdAndOwner(connection, botId, trustedUserId).flatMap {
      case true  => IO.pure(DeleteBotResponse(botId))
      case false => IO.raiseError(BackendError.NotFound("BotProfile", botId.value.toString))
    }

object DeleteBotMessage:
  given Encoder[DeleteBotMessage] = deriveEncoder[DeleteBotMessage]
  given Decoder[DeleteBotMessage] = deriveDecoder[DeleteBotMessage]
