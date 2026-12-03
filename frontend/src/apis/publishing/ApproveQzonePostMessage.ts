import { APIMessage } from '@/apis/shared/APIMessage'
import type { ApproveQzonePostResponse } from '@/apis/publishing/objects'

export class ApproveQzonePostMessage extends APIMessage<ApproveQzonePostResponse> {
  constructor(readonly postId: number) {
    super()
  }
}
