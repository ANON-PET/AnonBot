import { APIMessage } from '@/apis/shared/APIMessage'
import type { AddBotSkillResponse, SkillType } from '@/apis/skills/objects'

export class AddBotSkillMessage extends APIMessage<AddBotSkillResponse> {
  constructor(
    readonly botId: number,
    readonly name: string,
    readonly skillType: SkillType,
    readonly instructions: string,
  ) {
    super()
  }
}
