import { APIMessage } from '@/apis/shared/APIMessage'
import type { GetBotDetailResponse } from '@/apis/bots/objects'

export class GetBotDetailMessage extends APIMessage<GetBotDetailResponse> {
  constructor(readonly botId: number) {
    super()
  }
}
