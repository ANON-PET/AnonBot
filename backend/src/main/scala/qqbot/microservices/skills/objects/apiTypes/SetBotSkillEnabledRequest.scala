package qqbot.microservices.skills.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.skills.objects.BotSkillId

final case class SetBotSkillEnabledRequest(
  skillId: BotSkillId,
  enabled: Boolean
)

object SetBotSkillEnabledRequest:
  given Encoder[SetBotSkillEnabledRequest] =
    deriveEncoder[SetBotSkillEnabledRequest]
  given Decoder[SetBotSkillEnabledRequest] =
    deriveDecoder[SetBotSkillEnabledRequest]
