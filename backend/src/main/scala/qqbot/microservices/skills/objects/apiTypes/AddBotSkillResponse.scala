package qqbot.microservices.skills.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.skills.objects.BotSkill

final case class AddBotSkillResponse(skill: BotSkill)

object AddBotSkillResponse:
  given Encoder[AddBotSkillResponse] = deriveEncoder[AddBotSkillResponse]
  given Decoder[AddBotSkillResponse] = deriveDecoder[AddBotSkillResponse]
