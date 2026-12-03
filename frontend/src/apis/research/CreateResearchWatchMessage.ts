import { APIMessage } from '@/apis/shared/APIMessage'
import type { CreateResearchWatchResponse, ResearchPlatform } from '@/apis/research/objects'

export class CreateResearchWatchMessage extends APIMessage<CreateResearchWatchResponse> {
  constructor(
    readonly platform: ResearchPlatform,
    readonly query: string,
    readonly preference: string,
  ) { super() }
}
