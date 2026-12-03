import { APIMessage } from '@/apis/shared/APIMessage'
import type { CreateBotResponse } from '@/apis/bots/objects'

export class CreateBotMessage extends APIMessage<CreateBotResponse> {
  constructor(
    readonly templateId: number | null,
    readonly name: string,
    readonly avatarUrl: string | null,
  ) {
    super()
  }
}
