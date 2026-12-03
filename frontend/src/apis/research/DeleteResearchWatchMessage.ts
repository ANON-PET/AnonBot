import { APIMessage } from '@/apis/shared/APIMessage'
import type { DeleteResearchWatchResponse } from '@/apis/research/objects'

export class DeleteResearchWatchMessage extends APIMessage<DeleteResearchWatchResponse> {
  constructor(readonly watchId: number) { super() }
}
