package qqbot.microservices.bots.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.objects.BotPersona
import qqbot.microservices.bots.objects.apiTypes.UpdateBotPersonaResponse
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class UpdateBotPersonaMessage(
  trustedUserId: UserId,
  botId: BotId,
  persona: BotPersona
) extends APIMessage[UpdateBotPersonaResponse]:
  override def plan(connection: Connection): IO[UpdateBotPersonaResponse] =
    for
      existing <- BotProfileTable
        .findById(connection, botId)
        .flatMap(
          IO.fromOption(_)(
            BackendError.NotFound("BotProfile", botId.value.toString)
          )
        )
      _ <-
        if existing.ownerId != trustedUserId then
          IO.raiseError(
            BackendError.Forbidden("Only the Bot owner can edit its persona")
          )
        else IO.unit
      updated <- BotProfileTable
        .updatePersona(connection, botId, persona)
        .flatMap(
          IO.fromOption(_)(
            BackendError.NotFound("BotProfile", botId.value.toString)
          )
        )
    yield UpdateBotPersonaResponse(updated)

object UpdateBotPersonaMessage:
  given Encoder[UpdateBotPersonaMessage] = deriveEncoder[UpdateBotPersonaMessage]
  given Decoder[UpdateBotPersonaMessage] = deriveDecoder[UpdateBotPersonaMessage]
