import { APIMessage } from '@/apis/shared/APIMessage'
import type { ListBotMemoriesResponse } from '@/apis/conversations/objects'

export class ListBotMemoriesMessage extends APIMessage<ListBotMemoriesResponse> {
  constructor(readonly botId: number) {
    super()
  }
}
