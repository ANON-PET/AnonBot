import { APIMessage } from '@/apis/shared/APIMessage'
import type { GetQzonePostDetailResponse } from '@/apis/publishing/objects'
export class GetQzonePostDetailMessage extends APIMessage<GetQzonePostDetailResponse> {
  constructor(readonly targetUin: number, readonly postId: string) { super() }
}
