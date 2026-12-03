import { APIMessage } from '@/apis/shared/APIMessage'
import type { ResearchMentionDraftResponse } from '@/apis/research/objects'
export class CreateResearchMentionDraftMessage extends APIMessage<ResearchMentionDraftResponse> {
  constructor(readonly candidateId: number, readonly text: string) { super() }
}
