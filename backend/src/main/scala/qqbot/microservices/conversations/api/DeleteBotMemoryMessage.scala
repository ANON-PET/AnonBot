package qqbot.microservices.conversations.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.conversations.objects.BotMemoryId
import qqbot.microservices.conversations.objects.apiTypes.DeleteBotMemoryResponse
import qqbot.microservices.conversations.tables.BotMemoryTable.BotMemoryTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class DeleteBotMemoryMessage(
  trustedUserId: UserId,
  botId: BotId,
  memoryId: BotMemoryId
) extends APIMessage[DeleteBotMemoryResponse]:
  override def plan(connection: Connection): IO[DeleteBotMemoryResponse] =
    for
      bot <- BotProfileTable.findById(connection, botId).flatMap(
        IO.fromOption(_)(BackendError.NotFound("BotProfile", botId.value.toString))
      )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else IO.raiseError(BackendError.Forbidden("Only the Bot owner can delete memories"))
      deleted <- BotMemoryTable.deleteByIdAndBotId(connection, memoryId, botId)
      _ <-
        if deleted then IO.unit
        else IO.raiseError(BackendError.NotFound("BotMemory", memoryId.value.toString))
    yield DeleteBotMemoryResponse(memoryId)

object DeleteBotMemoryMessage:
  given Encoder[DeleteBotMemoryMessage] = deriveEncoder[DeleteBotMemoryMessage]
  given Decoder[DeleteBotMemoryMessage] = deriveDecoder[DeleteBotMemoryMessage]
