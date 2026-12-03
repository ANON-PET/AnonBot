package qqbot.microservices.research.routes

import qqbot.infrastructure.routing.{
  AuthenticatedNoRequestRoute,
  AuthenticatedRoute,
  RegisteredRoute
}
import qqbot.microservices.research.api.{
  CreateResearchDigestMessage,
  DeleteResearchItemMessage,
  DiscoverResearchSourcesMessage,
  InspectResearchSourceMessage,
  ListResearchItemsMessage,
  CreateResearchWatchMessage,
  ListResearchWatchesMessage,
  DeleteResearchWatchMessage,
  UpsertResearchMentionProfileMessage, DeleteResearchMentionProfileMessage,
  ListResearchMentionsMessage, CreateResearchMentionDraftMessage,
  UpdateResearchMentionDraftMessage, ApproveResearchMentionDraftMessage,
  DeleteResearchMentionDraftMessage
}
import qqbot.microservices.research.objects.apiTypes.{
  CreateResearchDigestRequest,
  CreateResearchDigestResponse,
  DeleteResearchItemRequest,
  DeleteResearchItemResponse,
  DiscoverResearchSourcesRequest,
  DiscoverResearchSourcesResponse,
  InspectResearchSourceRequest,
  InspectResearchSourceResponse,
  ListResearchItemsResponse,
  CreateResearchWatchRequest,
  CreateResearchWatchResponse,
  ListResearchWatchesResponse,
  DeleteResearchWatchRequest,
  DeleteResearchWatchResponse,
  UpsertResearchMentionProfileRequest, ResearchMentionProfileResponse,
  ResearchMentionPlatformRequest, DeleteResearchMentionProfileResponse,
  ListResearchMentionsResponse, CreateResearchMentionDraftRequest,
  ResearchMentionDraftResponse, ResearchMentionDraftIdRequest,
  UpdateResearchMentionDraftRequest, DeleteResearchMentionDraftResponse
}

object ResearchRoutes:
  val routes: List[RegisteredRoute] =
    List(
      AuthenticatedRoute[UpsertResearchMentionProfileRequest, ResearchMentionProfileResponse](
        classOf[UpsertResearchMentionProfileMessage],
        (trustedUserId, request) => UpsertResearchMentionProfileMessage(
          trustedUserId, request.platform, request.accountId, request.displayName
        )
      ),
      AuthenticatedRoute[ResearchMentionPlatformRequest, DeleteResearchMentionProfileResponse](
        classOf[DeleteResearchMentionProfileMessage],
        (trustedUserId, request) => DeleteResearchMentionProfileMessage(trustedUserId, request.platform)
      ),
      AuthenticatedNoRequestRoute[ListResearchMentionsResponse](
        classOf[ListResearchMentionsMessage], ListResearchMentionsMessage.apply
      ),
      AuthenticatedRoute[CreateResearchMentionDraftRequest, ResearchMentionDraftResponse](
        classOf[CreateResearchMentionDraftMessage],
        (trustedUserId, request) => CreateResearchMentionDraftMessage(trustedUserId, request.candidateId, request.text)
      ),
      AuthenticatedRoute[UpdateResearchMentionDraftRequest, ResearchMentionDraftResponse](
        classOf[UpdateResearchMentionDraftMessage],
        (trustedUserId, request) => UpdateResearchMentionDraftMessage(trustedUserId, request.draftId, request.text)
      ),
      AuthenticatedRoute[ResearchMentionDraftIdRequest, ResearchMentionDraftResponse](
        classOf[ApproveResearchMentionDraftMessage],
        (trustedUserId, request) => ApproveResearchMentionDraftMessage(trustedUserId, request.draftId)
      ),
      AuthenticatedRoute[ResearchMentionDraftIdRequest, DeleteResearchMentionDraftResponse](
        classOf[DeleteResearchMentionDraftMessage],
        (trustedUserId, request) => DeleteResearchMentionDraftMessage(trustedUserId, request.draftId)
      ),
      AuthenticatedRoute[CreateResearchWatchRequest, CreateResearchWatchResponse](
        classOf[CreateResearchWatchMessage],
        (trustedUserId, request) => CreateResearchWatchMessage(
          trustedUserId, request.platform, request.query, request.preference
        )
      ),
      AuthenticatedNoRequestRoute[ListResearchWatchesResponse](
        classOf[ListResearchWatchesMessage],
        ListResearchWatchesMessage.apply
      ),
      AuthenticatedRoute[DeleteResearchWatchRequest, DeleteResearchWatchResponse](
        classOf[DeleteResearchWatchMessage],
        (trustedUserId, request) => DeleteResearchWatchMessage(trustedUserId, request.watchId)
      ),
      AuthenticatedRoute[CreateResearchDigestRequest, CreateResearchDigestResponse](
        classOf[CreateResearchDigestMessage],
        (trustedUserId, request) =>
          CreateResearchDigestMessage(
            trustedUserId,
            request.sourceUrl,
            request.title,
            request.sourceText
          )
      ),
      AuthenticatedNoRequestRoute[ListResearchItemsResponse](
        classOf[ListResearchItemsMessage],
        ListResearchItemsMessage.apply
      ),
      AuthenticatedRoute[InspectResearchSourceRequest, InspectResearchSourceResponse](
        classOf[InspectResearchSourceMessage],
        (trustedUserId, request) =>
          InspectResearchSourceMessage(trustedUserId, request.sourceUrl)
      ),
      AuthenticatedRoute[DiscoverResearchSourcesRequest, DiscoverResearchSourcesResponse](
        classOf[DiscoverResearchSourcesMessage],
        (trustedUserId, request) =>
          DiscoverResearchSourcesMessage(
            trustedUserId,
            request.platform,
            request.query,
            request.preference
          )
      ),
      AuthenticatedRoute[DeleteResearchItemRequest, DeleteResearchItemResponse](
        classOf[DeleteResearchItemMessage],
        (trustedUserId, request) =>
          DeleteResearchItemMessage(trustedUserId, request.itemId)
      )
    )
