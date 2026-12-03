import { APIMessage } from '@/apis/shared/APIMessage'
import type { CreateQzoneCommentResponse, QzoneCommentKind } from '@/apis/publishing/objects'
export class CreateQzoneCommentMessage extends APIMessage<CreateQzoneCommentResponse> {
  constructor(
    readonly kind: QzoneCommentKind,
    readonly targetUin: number,
    readonly postId: string,
    readonly parentCommentId: string | null,
    readonly parentAuthorUin: number | null,
    readonly content: string,
    readonly scheduledAt: string,
  ) { super() }
}
