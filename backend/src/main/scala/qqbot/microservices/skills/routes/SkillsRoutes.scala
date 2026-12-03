package qqbot.microservices.skills.routes

import qqbot.microservices.skills.api.{AddBotSkillMessage, SetBotSkillEnabledMessage}
import qqbot.microservices.skills.objects.apiTypes.{
  AddBotSkillRequest,
  AddBotSkillResponse,
  SetBotSkillEnabledRequest,
  SetBotSkillEnabledResponse
}
import qqbot.infrastructure.routing.{AuthenticatedRoute, RegisteredRoute}

object SkillsRoutes:
  val routes: List[RegisteredRoute] =
    List(
      AuthenticatedRoute[AddBotSkillRequest, AddBotSkillResponse](
        classOf[AddBotSkillMessage],
        (trustedUserId, request) =>
          AddBotSkillMessage(
            trustedUserId = trustedUserId,
            botId = request.botId,
            name = request.name,
            skillType = request.skillType,
            instructions = request.instructions
          )
      ),
      AuthenticatedRoute[SetBotSkillEnabledRequest, SetBotSkillEnabledResponse](
        classOf[SetBotSkillEnabledMessage],
        (trustedUserId, request) =>
          SetBotSkillEnabledMessage(
            trustedUserId = trustedUserId,
            skillId = request.skillId,
            enabled = request.enabled
          )
      )
    )
