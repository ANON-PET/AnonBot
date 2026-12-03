import { APIMessage } from '@/apis/shared/APIMessage'
import type { ResearchMentionProfileResponse } from '@/apis/research/objects'
export class UpsertResearchMentionProfileMessage extends APIMessage<ResearchMentionProfileResponse> {
  constructor(readonly platform: 'bilibili' | 'heybox', readonly accountId: string,
    readonly displayName: string) { super() }
}
