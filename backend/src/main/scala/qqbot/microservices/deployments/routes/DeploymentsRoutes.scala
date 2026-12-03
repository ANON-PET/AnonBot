package qqbot.microservices.deployments.routes

import qqbot.microservices.deployments.api.{
  ApplySnowLumaConfigMessage,
  CreateDeploymentMessage,
  DeleteDeploymentMessage,
  RegenerateOneBotSetupMessage
}
import qqbot.microservices.deployments.objects.apiTypes.{
  ApplySnowLumaConfigRequest,
  ApplySnowLumaConfigResponse,
  CreateDeploymentRequest,
  CreateDeploymentResponse,
  DeleteDeploymentRequest,
  DeleteDeploymentResponse,
  RegenerateOneBotSetupRequest,
  RegenerateOneBotSetupResponse
}
import qqbot.infrastructure.routing.{AuthenticatedRoute, RegisteredRoute}

object DeploymentsRoutes:
  val routes: List[RegisteredRoute] =
    List(
      AuthenticatedRoute[ApplySnowLumaConfigRequest, ApplySnowLumaConfigResponse](
        classOf[ApplySnowLumaConfigMessage],
        (trustedUserId, request) =>
          ApplySnowLumaConfigMessage(
            trustedUserId,
            request.deploymentId,
            request.accessToken
          )
      ),
      AuthenticatedRoute[CreateDeploymentRequest, CreateDeploymentResponse](
        classOf[CreateDeploymentMessage],
        (trustedUserId, request) =>
          CreateDeploymentMessage(
            trustedUserId = trustedUserId,
            botId = request.botId,
            platform = request.platform,
            externalBotId = request.externalBotId,
            authorizedRequesterId = request.authorizedRequesterId
          )
      ),
      AuthenticatedRoute[DeleteDeploymentRequest, DeleteDeploymentResponse](
        classOf[DeleteDeploymentMessage],
        (trustedUserId, request) =>
          DeleteDeploymentMessage(trustedUserId, request.deploymentId)
      ),
      AuthenticatedRoute[
        RegenerateOneBotSetupRequest,
        RegenerateOneBotSetupResponse
      ](
        classOf[RegenerateOneBotSetupMessage],
        (trustedUserId, request) =>
          RegenerateOneBotSetupMessage(trustedUserId, request.deploymentId)
      )
    )
