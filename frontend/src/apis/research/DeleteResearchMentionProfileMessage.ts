import { APIMessage } from '@/apis/shared/APIMessage'
import type { DeleteResearchMentionProfileResponse } from '@/apis/research/objects'
export class DeleteResearchMentionProfileMessage extends APIMessage<DeleteResearchMentionProfileResponse> {
  constructor(readonly platform: 'bilibili' | 'heybox') { super() }
}
