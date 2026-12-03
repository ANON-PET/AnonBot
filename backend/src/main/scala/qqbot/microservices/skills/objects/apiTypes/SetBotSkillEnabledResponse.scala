package qqbot.microservices.skills.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.skills.objects.BotSkill

final case class SetBotSkillEnabledResponse(skill: BotSkill)

object SetBotSkillEnabledResponse:
  given Encoder[SetBotSkillEnabledResponse] = deriveEncoder[SetBotSkillEnabledResponse]
  given Decoder[SetBotSkillEnabledResponse] = deriveDecoder[SetBotSkillEnabledResponse]
