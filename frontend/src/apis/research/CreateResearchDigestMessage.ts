import { APIMessage } from '@/apis/shared/APIMessage'
import type { CreateResearchDigestResponse } from '@/apis/research/objects'

export class CreateResearchDigestMessage extends APIMessage<CreateResearchDigestResponse> {
  constructor(
    readonly sourceUrl: string,
    readonly title: string,
    readonly sourceText: string,
  ) {
    super()
  }
}
