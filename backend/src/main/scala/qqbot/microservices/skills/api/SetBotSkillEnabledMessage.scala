package qqbot.microservices.skills.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.skills.objects.BotSkillId
import qqbot.microservices.skills.objects.apiTypes.SetBotSkillEnabledResponse
import qqbot.microservices.skills.tables.BotSkillTable.BotSkillTable
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class SetBotSkillEnabledMessage(
  trustedUserId: UserId,
  skillId: BotSkillId,
  enabled: Boolean
) extends APIMessage[SetBotSkillEnabledResponse]:
  override def plan(connection: Connection): IO[SetBotSkillEnabledResponse] =
    for
      skill <- BotSkillTable
        .findById(connection, skillId)
        .flatMap(
          IO.fromOption(_)(
            BackendError.NotFound("BotSkill", skillId.value.toString)
          )
        )
      bot <- BotProfileTable
        .findById(connection, skill.botId)
        .flatMap(
          IO.fromOption(_)(
            BackendError.NotFound("BotProfile", skill.botId.value.toString)
          )
        )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else
          IO.raiseError(
            BackendError.Forbidden("Only the Bot owner can update skills")
          )
      updated <- BotSkillTable
        .updateEnabled(connection, skillId, enabled)
        .flatMap(
          IO.fromOption(_)(
            BackendError.NotFound("BotSkill", skillId.value.toString)
          )
        )
    yield SetBotSkillEnabledResponse(updated)

object SetBotSkillEnabledMessage:
  given Encoder[SetBotSkillEnabledMessage] = deriveEncoder[SetBotSkillEnabledMessage]
  given Decoder[SetBotSkillEnabledMessage] = deriveDecoder[SetBotSkillEnabledMessage]
