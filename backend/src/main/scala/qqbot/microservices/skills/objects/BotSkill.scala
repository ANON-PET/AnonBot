package qqbot.microservices.skills.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId

final case class BotSkill(
  id: BotSkillId,
  botId: BotId,
  name: SkillName,
  skillType: SkillType,
  instructions: SkillInstructions,
  enabled: Boolean
)

object BotSkill:
  given Encoder[BotSkill] = deriveEncoder[BotSkill]
  given Decoder[BotSkill] = deriveDecoder[BotSkill]
