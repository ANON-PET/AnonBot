import { APIMessage } from '@/apis/shared/APIMessage'
import type { BotPersona, UpdateBotPersonaResponse } from '@/apis/bots/objects'

export class UpdateBotPersonaMessage extends APIMessage<UpdateBotPersonaResponse> {
  constructor(
    readonly botId: number,
    readonly persona: BotPersona,
  ) {
    super()
  }
}
