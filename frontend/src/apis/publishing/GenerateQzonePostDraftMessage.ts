import { APIMessage } from '@/apis/shared/APIMessage'
import type { GenerateQzonePostDraftResponse } from '@/apis/publishing/objects'

export class GenerateQzonePostDraftMessage extends APIMessage<GenerateQzonePostDraftResponse> {
  constructor(readonly botId: number, readonly brief: string) {
    super()
  }
}
