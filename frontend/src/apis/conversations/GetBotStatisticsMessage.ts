import { APIMessage } from '@/apis/shared/APIMessage'
import type { GetBotStatisticsResponse } from '@/apis/conversations/objects'

export class GetBotStatisticsMessage extends APIMessage<GetBotStatisticsResponse> {
  constructor(readonly botId: number) {
    super()
  }
}
