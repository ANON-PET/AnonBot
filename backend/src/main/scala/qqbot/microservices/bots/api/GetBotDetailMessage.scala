package qqbot.microservices.bots.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.objects.apiTypes.GetBotDetailResponse
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.microservices.conversations.tables.ConversationTable.ConversationTable
import qqbot.microservices.skills.tables.BotSkillTable.BotSkillTable
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class GetBotDetailMessage(
  trustedUserId: UserId,
  botId: BotId
) extends APIMessage[GetBotDetailResponse]:
  override def plan(connection: Connection): IO[GetBotDetailResponse] =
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
            BackendError.Forbidden("Only the Bot owner can view its details")
          )
      skills <- BotSkillTable.listByBotId(connection, botId)
      deployments <- BotDeploymentTable.listByBotId(connection, botId)
      sandbox <- ConversationTable.findWebSandboxByBotId(connection, botId)
    yield GetBotDetailResponse(bot, skills, deployments, sandbox.map(_.id))

object GetBotDetailMessage:
  given Encoder[GetBotDetailMessage] = deriveEncoder[GetBotDetailMessage]
  given Decoder[GetBotDetailMessage] = deriveDecoder[GetBotDetailMessage]
