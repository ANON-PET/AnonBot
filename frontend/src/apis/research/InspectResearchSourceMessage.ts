import { APIMessage } from '@/apis/shared/APIMessage'
import type { InspectResearchSourceResponse } from '@/apis/research/objects'

export class InspectResearchSourceMessage extends APIMessage<InspectResearchSourceResponse> {
  constructor(readonly sourceUrl: string) {
    super()
  }
}
