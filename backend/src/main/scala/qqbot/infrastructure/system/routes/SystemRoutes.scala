package qqbot.infrastructure.system.routes

import qqbot.infrastructure.routing.{AuthenticatedNoRequestRoute, AuthenticatedRoute, RegisteredRoute}
import qqbot.infrastructure.system.api.{GetConnectionStatusMessage, SaveModelKeyMessage, StartSnowLumaMessage, StopSnowLumaMessage, TestModelKeyMessage}
import qqbot.infrastructure.system.objects.apiTypes.{GetConnectionStatusResponse, SaveModelKeyRequest, SaveModelKeyResponse, SnowLumaProcessResponse, TestModelKeyRequest, TestModelKeyResponse}

object SystemRoutes:
  val routes: List[RegisteredRoute] = List(
    AuthenticatedRoute[SaveModelKeyRequest, SaveModelKeyResponse](
      classOf[SaveModelKeyMessage],
      (trustedUserId, request) => SaveModelKeyMessage(trustedUserId, request.purpose, request.apiKey)
    ),
    AuthenticatedRoute[TestModelKeyRequest, TestModelKeyResponse](
      classOf[TestModelKeyMessage],
      (trustedUserId, request) => TestModelKeyMessage(trustedUserId, request.purpose)
    ),
    AuthenticatedNoRequestRoute[GetConnectionStatusResponse](
      classOf[GetConnectionStatusMessage],
      GetConnectionStatusMessage.apply
    ),
    AuthenticatedNoRequestRoute[SnowLumaProcessResponse](
      classOf[StartSnowLumaMessage], StartSnowLumaMessage.apply
    ),
    AuthenticatedNoRequestRoute[SnowLumaProcessResponse](
      classOf[StopSnowLumaMessage], StopSnowLumaMessage.apply
    )
  )
