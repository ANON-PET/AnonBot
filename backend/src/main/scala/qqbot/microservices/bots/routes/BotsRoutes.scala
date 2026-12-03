package qqbot.microservices.bots.routes

import qqbot.microservices.bots.api.{
  CreateBotMessage,
  DeleteBotMessage,
  GetBotDetailMessage,
  GenerateBotPersonaMessage,
  ListMyBotsMessage,
  UpdateBotPersonaMessage
}
import qqbot.microservices.bots.objects.apiTypes.{
  CreateBotRequest,
  CreateBotResponse,
  DeleteBotRequest,
  DeleteBotResponse,
  GetBotDetailRequest,
  GetBotDetailResponse,
  GenerateBotPersonaRequest,
  GenerateBotPersonaResponse,
  ListMyBotsResponse,
  UpdateBotPersonaRequest,
  UpdateBotPersonaResponse
}
import qqbot.infrastructure.routing.{AuthenticatedNoRequestRoute, AuthenticatedRoute, RegisteredRoute}

object BotsRoutes:
  val routes: List[RegisteredRoute] =
    List(
      AuthenticatedRoute[CreateBotRequest, CreateBotResponse](
        classOf[CreateBotMessage],
        (trustedUserId, request) =>
          CreateBotMessage(
            trustedUserId = trustedUserId,
            templateId = request.templateId,
            name = request.name,
            avatarUrl = request.avatarUrl
          )
      ),
      AuthenticatedRoute[UpdateBotPersonaRequest, UpdateBotPersonaResponse](
        classOf[UpdateBotPersonaMessage],
        (trustedUserId, request) =>
          UpdateBotPersonaMessage(
            trustedUserId = trustedUserId,
            botId = request.botId,
            persona = request.persona
          )
      ),
      AuthenticatedRoute[DeleteBotRequest, DeleteBotResponse](
        classOf[DeleteBotMessage],
        (trustedUserId, request) =>
          DeleteBotMessage(trustedUserId, request.botId)
      ),
      AuthenticatedRoute[GenerateBotPersonaRequest, GenerateBotPersonaResponse](
        classOf[GenerateBotPersonaMessage],
        (trustedUserId, request) =>
          GenerateBotPersonaMessage(trustedUserId, request.botId, request.brief)
      ),
      AuthenticatedRoute[GetBotDetailRequest, GetBotDetailResponse](
        classOf[GetBotDetailMessage],
        (trustedUserId, request) =>
          GetBotDetailMessage(
            trustedUserId = trustedUserId,
            botId = request.botId
          )
      ),
      AuthenticatedNoRequestRoute[ListMyBotsResponse](
        classOf[ListMyBotsMessage],
        ListMyBotsMessage.apply
      )
    )
