import { APIMessage } from '@/apis/shared/APIMessage'
import type { ApproveQzoneCommentResponse } from '@/apis/publishing/objects'
export class ApproveQzoneCommentMessage extends APIMessage<ApproveQzoneCommentResponse> {
  constructor(readonly commentId: number) { super() }
}
