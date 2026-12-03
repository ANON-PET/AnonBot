import { APIMessage } from '@/apis/shared/APIMessage'
import type { DeleteBotResponse } from '@/apis/bots/objects'

export class DeleteBotMessage extends APIMessage<DeleteBotResponse> {
  constructor(readonly botId: number) {
    super()
  }
}
