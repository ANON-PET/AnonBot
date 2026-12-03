import { APIMessage } from '@/apis/shared/APIMessage'
import type { ResearchMentionDraftResponse } from '@/apis/research/objects'
export class UpdateResearchMentionDraftMessage extends APIMessage<ResearchMentionDraftResponse> {
  constructor(readonly draftId: number, readonly text: string) { super() }
}
