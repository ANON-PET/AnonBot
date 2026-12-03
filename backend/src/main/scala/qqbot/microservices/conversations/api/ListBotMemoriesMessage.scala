package qqbot.microservices.conversations.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.conversations.objects.apiTypes.ListBotMemoriesResponse
import qqbot.microservices.conversations.tables.BotMemoryTable.BotMemoryTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class ListBotMemoriesMessage(
  trustedUserId: UserId,
  botId: BotId
) extends APIMessage[ListBotMemoriesResponse]:
  override def plan(connection: Connection): IO[ListBotMemoriesResponse] =
    for
      bot <- BotProfileTable.findById(connection, botId).flatMap(
        IO.fromOption(_)(BackendError.NotFound("BotProfile", botId.value.toString))
      )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else IO.raiseError(BackendError.Forbidden("Only the Bot owner can view memories"))
      memories <- BotMemoryTable.listByBotId(connection, botId)
    yield ListBotMemoriesResponse(memories)

object ListBotMemoriesMessage:
  given Encoder[ListBotMemoriesMessage] = deriveEncoder[ListBotMemoriesMessage]
  given Decoder[ListBotMemoriesMessage] = deriveDecoder[ListBotMemoriesMessage]
