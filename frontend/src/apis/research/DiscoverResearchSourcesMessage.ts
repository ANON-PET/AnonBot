import { APIMessage } from '@/apis/shared/APIMessage'
import type { DiscoverResearchSourcesResponse, ResearchPlatform } from '@/apis/research/objects'

export class DiscoverResearchSourcesMessage extends APIMessage<DiscoverResearchSourcesResponse> {
  constructor(
    readonly platform: ResearchPlatform,
    readonly query: string,
    readonly preference: string,
  ) {
    super()
  }
}
