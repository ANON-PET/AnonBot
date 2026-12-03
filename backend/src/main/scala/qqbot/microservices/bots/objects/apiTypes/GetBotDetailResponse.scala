package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotProfile
import qqbot.microservices.conversations.objects.ConversationId
import qqbot.microservices.deployments.objects.BotDeployment
import qqbot.microservices.skills.objects.BotSkill

final case class GetBotDetailResponse(
  bot: BotProfile,
  skills: List[BotSkill],
  deployments: List[BotDeployment],
  sandboxConversationId: Option[ConversationId]
)

object GetBotDetailResponse:
  given Encoder[GetBotDetailResponse] = deriveEncoder[GetBotDetailResponse]
  given Decoder[GetBotDetailResponse] = deriveDecoder[GetBotDetailResponse]
