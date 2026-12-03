import { APIMessage } from '@/apis/shared/APIMessage'
import type { ResearchMentionDraftResponse } from '@/apis/research/objects'
export class ApproveResearchMentionDraftMessage extends APIMessage<ResearchMentionDraftResponse> {
  constructor(readonly draftId: number) { super() }
}
