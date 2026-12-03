package qqbot.microservices.publishing.routes

import qqbot.infrastructure.routing.{AuthenticatedNoRequestRoute, AuthenticatedRoute, RegisteredRoute}
import qqbot.microservices.publishing.api.{
  AddQzoneAllowedAccountMessage,
  RemoveQzoneAllowedAccountMessage,
  CreateQzoneCommentMessage,
  GenerateQzonePostDraftMessage,
  ListQzoneCommentsMessage,
  ApproveQzoneCommentMessage,
  DeleteQzoneCommentMessage,
  ListQzoneTargetPostsMessage,
  GetQzonePostDetailMessage,
  ApproveQzonePostMessage,
  CreateQzonePostMessage,
  DeleteQzonePostMessage,
  ListQzonePostsMessage
}
import qqbot.microservices.publishing.objects.apiTypes.{
  QzoneAccountRequest,
  QzoneAccountResponse,
  QzoneCommentIdRequest,
  CreateQzoneCommentRequest,
  GenerateQzonePostDraftRequest,
  GenerateQzonePostDraftResponse,
  CreateQzoneCommentResponse,
  ListQzoneCommentsResponse,
  ApproveQzoneCommentResponse,
  DeleteQzoneCommentResponse,
  ListQzoneTargetPostsResponse,
  GetQzonePostDetailRequest,
  GetQzonePostDetailResponse,
  ApproveQzonePostResponse,
  CreateQzonePostRequest,
  CreateQzonePostResponse,
  DeleteQzonePostResponse,
  ListQzonePostsResponse,
  QzonePostIdRequest
}

object PublishingRoutes:
  val routes: List[RegisteredRoute] = List(
    AuthenticatedRoute[GenerateQzonePostDraftRequest, GenerateQzonePostDraftResponse](
      classOf[GenerateQzonePostDraftMessage],
      (trustedUserId, request) =>
        GenerateQzonePostDraftMessage(trustedUserId, request.botId, request.brief)
    ),
    AuthenticatedRoute[QzoneAccountRequest, QzoneAccountResponse](
      classOf[AddQzoneAllowedAccountMessage],
      (trustedUserId, request) => AddQzoneAllowedAccountMessage(trustedUserId, request.targetUin)
    ),
    AuthenticatedRoute[QzoneAccountRequest, QzoneAccountResponse](
      classOf[RemoveQzoneAllowedAccountMessage],
      (trustedUserId, request) => RemoveQzoneAllowedAccountMessage(trustedUserId, request.targetUin)
    ),
    AuthenticatedRoute[QzoneAccountRequest, ListQzoneTargetPostsResponse](
      classOf[ListQzoneTargetPostsMessage],
      (trustedUserId, request) => ListQzoneTargetPostsMessage(trustedUserId, request.targetUin)
    ),
    AuthenticatedRoute[GetQzonePostDetailRequest, GetQzonePostDetailResponse](
      classOf[GetQzonePostDetailMessage],
      (trustedUserId, request) => GetQzonePostDetailMessage(trustedUserId, request.targetUin, request.postId)
    ),
    AuthenticatedNoRequestRoute[ListQzoneCommentsResponse](
      classOf[ListQzoneCommentsMessage], ListQzoneCommentsMessage.apply
    ),
    AuthenticatedRoute[CreateQzoneCommentRequest, CreateQzoneCommentResponse](
      classOf[CreateQzoneCommentMessage],
      (trustedUserId, request) => CreateQzoneCommentMessage(
        trustedUserId, request.kind, request.targetUin, request.postId,
        request.parentCommentId, request.parentAuthorUin, request.content, request.scheduledAt
      )
    ),
    AuthenticatedRoute[QzoneCommentIdRequest, ApproveQzoneCommentResponse](
      classOf[ApproveQzoneCommentMessage],
      (trustedUserId, request) => ApproveQzoneCommentMessage(trustedUserId, request.commentId)
    ),
    AuthenticatedRoute[QzoneCommentIdRequest, DeleteQzoneCommentResponse](
      classOf[DeleteQzoneCommentMessage],
      (trustedUserId, request) => DeleteQzoneCommentMessage(trustedUserId, request.commentId)
    ),
    AuthenticatedRoute[CreateQzonePostRequest, CreateQzonePostResponse](
      classOf[CreateQzonePostMessage],
      (trustedUserId, request) => CreateQzonePostMessage(
        trustedUserId, request.content, request.visibility, request.scheduledAt
      )
    ),
    AuthenticatedNoRequestRoute[ListQzonePostsResponse](
      classOf[ListQzonePostsMessage], ListQzonePostsMessage.apply
    ),
    AuthenticatedRoute[QzonePostIdRequest, ApproveQzonePostResponse](
      classOf[ApproveQzonePostMessage],
      (trustedUserId, request) => ApproveQzonePostMessage(trustedUserId, request.postId)
    ),
    AuthenticatedRoute[QzonePostIdRequest, DeleteQzonePostResponse](
      classOf[DeleteQzonePostMessage],
      (trustedUserId, request) => DeleteQzonePostMessage(trustedUserId, request.postId)
    )
  )
