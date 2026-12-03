import { APIMessage } from '@/apis/shared/APIMessage'
import type { DeleteQzoneCommentResponse } from '@/apis/publishing/objects'
export class DeleteQzoneCommentMessage extends APIMessage<DeleteQzoneCommentResponse> {
  constructor(readonly commentId: number) { super() }
}
