import { APIMessage } from '@/apis/shared/APIMessage'
import type { DeleteResearchMentionDraftResponse } from '@/apis/research/objects'
export class DeleteResearchMentionDraftMessage extends APIMessage<DeleteResearchMentionDraftResponse> {
  constructor(readonly draftId: number) { super() }
}
