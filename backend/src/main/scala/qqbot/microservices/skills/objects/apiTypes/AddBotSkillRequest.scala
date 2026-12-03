package qqbot.microservices.skills.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.skills.objects.SkillType
import qqbot.microservices.skills.objects.{SkillInstructions, SkillName}

final case class AddBotSkillRequest(
  botId: BotId,
  name: SkillName,
  skillType: SkillType,
  instructions: SkillInstructions
)

object AddBotSkillRequest:
  given Encoder[AddBotSkillRequest] = deriveEncoder[AddBotSkillRequest]
  given Decoder[AddBotSkillRequest] = deriveDecoder[AddBotSkillRequest]
