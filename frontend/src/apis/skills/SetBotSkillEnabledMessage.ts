import { APIMessage } from '@/apis/shared/APIMessage'
import type { SetBotSkillEnabledResponse } from '@/apis/skills/objects'

export class SetBotSkillEnabledMessage extends APIMessage<SetBotSkillEnabledResponse> {
  constructor(
    readonly skillId: number,
    readonly enabled: boolean,
  ) {
    super()
  }
}
