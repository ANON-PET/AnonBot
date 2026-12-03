export type QzoneVisibility = 'everyone' | 'friends' | 'only_me'
export type QzonePostStatus = 'draft' | 'approved' | 'sending' | 'published' | 'failed'

export interface QzonePostDraft {
  id: number
  ownerId: number
  content: string
  visibility: QzoneVisibility
  scheduledAt: string
  status: QzonePostStatus
  remoteTid: string | null
  failureReason: string | null
  createdAt: string
}

export interface CreateQzonePostResponse { post: QzonePostDraft }
export interface GenerateQzonePostDraftResponse { content: string }
export interface ListQzonePostsResponse {
  posts: QzonePostDraft[]
  connectorConfigured: boolean
}
export interface ApproveQzonePostResponse { post: QzonePostDraft }
export interface DeleteQzonePostResponse { deletedPostId: number }

export type QzoneCommentKind = 'own_reply' | 'allowed_comment' | 'allowed_reply'
export type QzoneCommentStatus = 'draft' | 'approved' | 'sending' | 'published' | 'failed'
export interface QzoneCommentDraft {
  id: number
  ownerId: number
  kind: QzoneCommentKind
  targetUin: number
  postId: string
  parentCommentId: string | null
  parentAuthorUin: number | null
  content: string
  scheduledAt: string
  status: QzoneCommentStatus
  remoteCommentId: string | null
  failureReason: string | null
  createdAt: string
}
export interface ListQzoneCommentsResponse {
  allowedAccounts: number[]
  comments: QzoneCommentDraft[]
  publisherAccount: number | null
}
export interface QzoneAccountResponse { targetUin: number }
export interface CreateQzoneCommentResponse { comment: QzoneCommentDraft }
export interface ApproveQzoneCommentResponse { comment: QzoneCommentDraft }
export interface DeleteQzoneCommentResponse { deletedCommentId: number }
export interface QzoneRemotePostSummary { postId: string; content: string; commentCount: number }
export interface QzoneRemoteCommentSummary {
  commentId: string; authorUin: number; authorName: string; content: string
}
export interface ListQzoneTargetPostsResponse {
  targetUin: number; posts: QzoneRemotePostSummary[]
}
export interface GetQzonePostDetailResponse {
  targetUin: number; post: QzoneRemotePostSummary; comments: QzoneRemoteCommentSummary[]
}
