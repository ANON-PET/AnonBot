export type SkillType =
  | 'question_answer'
  | 'reminder'
  | 'poll'
  | 'group_game'
  | 'daily_summary'

export interface BotSkill {
  id: number
  botId: number
  name: string
  skillType: SkillType
  instructions: string
  enabled: boolean
}

export interface AddBotSkillResponse { skill: BotSkill }
export interface SetBotSkillEnabledResponse { skill: BotSkill }
