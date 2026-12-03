import { APIMessage } from '@/apis/shared/APIMessage'
import type { GenerateBotPersonaResponse } from '@/apis/bots/objects'

export class GenerateBotPersonaMessage extends APIMessage<GenerateBotPersonaResponse> {
  constructor(
    readonly botId: number,
    readonly brief: string,
  ) {
    super()
  }
}
