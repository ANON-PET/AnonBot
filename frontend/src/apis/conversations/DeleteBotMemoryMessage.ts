import { APIMessage } from '@/apis/shared/APIMessage'
import type { DeleteBotMemoryResponse } from '@/apis/conversations/objects'

export class DeleteBotMemoryMessage extends APIMessage<DeleteBotMemoryResponse> {
  constructor(
    readonly botId: number,
    readonly memoryId: number,
  ) {
    super()
  }
}
