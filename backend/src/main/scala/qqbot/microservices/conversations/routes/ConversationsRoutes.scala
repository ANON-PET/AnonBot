package qqbot.microservices.conversations.routes

import qqbot.infrastructure.routing.{AuthenticatedRoute, RegisteredRoute}
import qqbot.microservices.conversations.api.{
  GetBotStatisticsMessage,
  DeleteBotMemoryMessage,
  ListBotMemoriesMessage,
  ListConversationMessagesMessage,
  ListBotConversationsMessage,
  SendSandboxMessageMessage,
  SummarizeSandboxMemoryMessage
}
import qqbot.microservices.conversations.objects.apiTypes.{
  GetBotStatisticsRequest,
  GetBotStatisticsResponse,
  DeleteBotMemoryRequest,
  DeleteBotMemoryResponse,
  ListBotMemoriesRequest,
  ListBotMemoriesResponse,
  ListConversationMessagesRequest,
  ListConversationMessagesResponse,
  ListBotConversationsRequest,
  ListBotConversationsResponse,
  SendSandboxMessageRequest,
  SendSandboxMessageResponse,
  SummarizeSandboxMemoryRequest,
  SummarizeSandboxMemoryResponse
}

object ConversationsRoutes:
  val routes: List[RegisteredRoute] =
    List(
      AuthenticatedRoute[ListBotConversationsRequest, ListBotConversationsResponse](
        classOf[ListBotConversationsMessage],
        (trustedUserId, request) => ListBotConversationsMessage(trustedUserId, request.botId)
      ),
      AuthenticatedRoute[
        ListConversationMessagesRequest,
        ListConversationMessagesResponse
      ](
        classOf[ListConversationMessagesMessage],
        (trustedUserId, request) =>
          ListConversationMessagesMessage(
            trustedUserId = trustedUserId,
            conversationId = request.conversationId
          )
      ),
      AuthenticatedRoute[GetBotStatisticsRequest, GetBotStatisticsResponse](
        classOf[GetBotStatisticsMessage],
        (trustedUserId, request) =>
          GetBotStatisticsMessage(
            trustedUserId = trustedUserId,
            botId = request.botId
          )
      ),
      AuthenticatedRoute[SendSandboxMessageRequest, SendSandboxMessageResponse](
        classOf[SendSandboxMessageMessage],
        (trustedUserId, request) =>
          SendSandboxMessageMessage(
            trustedUserId = trustedUserId,
            botId = request.botId,
            clientRequestId = request.clientRequestId,
            content = request.content
          )
      ),
      AuthenticatedRoute[ListBotMemoriesRequest, ListBotMemoriesResponse](
        classOf[ListBotMemoriesMessage],
        (trustedUserId, request) =>
          ListBotMemoriesMessage(trustedUserId, request.botId)
      ),
      AuthenticatedRoute[DeleteBotMemoryRequest, DeleteBotMemoryResponse](
        classOf[DeleteBotMemoryMessage],
        (trustedUserId, request) =>
          DeleteBotMemoryMessage(trustedUserId, request.botId, request.memoryId)
      ),
      AuthenticatedRoute[SummarizeSandboxMemoryRequest, SummarizeSandboxMemoryResponse](
        classOf[SummarizeSandboxMemoryMessage],
        (trustedUserId, request) =>
          SummarizeSandboxMemoryMessage(trustedUserId, request.botId)
      )
    )
