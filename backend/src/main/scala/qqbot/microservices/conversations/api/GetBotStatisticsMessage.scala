package qqbot.microservices.conversations.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.conversations.objects.apiTypes.GetBotStatisticsResponse
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.conversations.tables.ChatMessageTable.ChatMessageTable
import qqbot.microservices.conversations.tables.ConversationTable.ConversationTable
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class GetBotStatisticsMessage(
  trustedUserId: UserId,
  botId: BotId
) extends APIMessage[GetBotStatisticsResponse]:
  override def plan(connection: Connection): IO[GetBotStatisticsResponse] =
    for
      bot <- BotProfileTable
        .findById(connection, botId)
        .flatMap(
          IO.fromOption(_)(
            BackendError.NotFound("BotProfile", botId.value.toString)
          )
        )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else
          IO.raiseError(
            BackendError.Forbidden("Only the Bot owner can view its statistics")
          )
      totalConversations <- ConversationTable.countByBotId(connection, botId)
      totalMessages <- ChatMessageTable.countByBotId(connection, botId)
      activeDeployments <- BotDeploymentTable.countActiveByBotId(
        connection,
        botId
      )
      lastActiveAt <- ConversationTable.findLastActiveAtByBotId(
        connection,
        botId
      )
    yield GetBotStatisticsResponse(
      botId = botId,
      totalConversations = totalConversations,
      totalMessages = totalMessages,
      activeDeployments = activeDeployments,
      lastActiveAt = lastActiveAt
    )

object GetBotStatisticsMessage:
  given Encoder[GetBotStatisticsMessage] = deriveEncoder[GetBotStatisticsMessage]
  given Decoder[GetBotStatisticsMessage] = deriveDecoder[GetBotStatisticsMessage]
