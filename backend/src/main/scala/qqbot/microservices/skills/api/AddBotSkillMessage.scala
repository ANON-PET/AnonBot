package qqbot.microservices.skills.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.skills.objects.SkillType
import qqbot.microservices.skills.objects.{SkillInstructions, SkillName}
import qqbot.microservices.skills.objects.apiTypes.AddBotSkillResponse
import qqbot.microservices.skills.tables.BotSkillTable.BotSkillTable
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class AddBotSkillMessage(
  trustedUserId: UserId,
  botId: BotId,
  name: SkillName,
  skillType: SkillType,
  instructions: SkillInstructions
) extends APIMessage[AddBotSkillResponse]:
  override def plan(connection: Connection): IO[AddBotSkillResponse] =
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
            BackendError.Forbidden("Only the Bot owner can add skills")
          )
      existing <- BotSkillTable.findByBotIdAndName(connection, botId, name)
      _ <-
        if existing.isEmpty then IO.unit
        else
          IO.raiseError(
            BackendError.Conflict(s"Bot skill already exists: ${name.value}")
          )
      skill <- BotSkillTable.insert(
        connection,
        botId,
        name,
        skillType,
        instructions,
        enabled = true
      )
    yield AddBotSkillResponse(skill)

object AddBotSkillMessage:
  given Encoder[AddBotSkillMessage] = deriveEncoder[AddBotSkillMessage]
  given Decoder[AddBotSkillMessage] = deriveDecoder[AddBotSkillMessage]
