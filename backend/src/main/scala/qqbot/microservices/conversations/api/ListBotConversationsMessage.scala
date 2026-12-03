package qqbot.microservices.conversations.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.conversations.objects.apiTypes.ListBotConversationsResponse
import qqbot.microservices.conversations.tables.ConversationTable.ConversationTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class ListBotConversationsMessage(trustedUserId: UserId, botId: BotId)
    extends APIMessage[ListBotConversationsResponse]:
  override def plan(connection: Connection): IO[ListBotConversationsResponse] =
    for
      bot <- BotProfileTable.findById(connection, botId)
        .flatMap(IO.fromOption(_)(BackendError.NotFound("BotProfile", botId.value.toString)))
      _ <- if bot.ownerId == trustedUserId then IO.unit
        else IO.raiseError(BackendError.Forbidden("Only the Bot owner can list conversations"))
      conversations <- ConversationTable.listByBotId(connection, botId)
    yield ListBotConversationsResponse(conversations)
