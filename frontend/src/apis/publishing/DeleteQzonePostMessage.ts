import { APIMessage } from '@/apis/shared/APIMessage'
import type { DeleteQzonePostResponse } from '@/apis/publishing/objects'

export class DeleteQzonePostMessage extends APIMessage<DeleteQzonePostResponse> {
  constructor(readonly postId: number) {
    super()
  }
}
