import { APIMessage } from '@/apis/shared/APIMessage'
import type { DeleteResearchItemResponse } from '@/apis/research/objects'

export class DeleteResearchItemMessage extends APIMessage<DeleteResearchItemResponse> {
  constructor(readonly itemId: number) {
    super()
  }
}
