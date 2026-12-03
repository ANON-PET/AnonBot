import { APIMessage } from '@/apis/shared/APIMessage'
import type { ListQzoneTargetPostsResponse } from '@/apis/publishing/objects'
export class ListQzoneTargetPostsMessage extends APIMessage<ListQzoneTargetPostsResponse> {
  constructor(readonly targetUin: number) { super() }
}
