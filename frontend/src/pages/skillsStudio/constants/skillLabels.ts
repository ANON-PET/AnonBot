import type { SkillType } from '@/apis/skills/objects'

export const skillLabels: Record<SkillType, string> = {
  question_answer: '知识问答',
  reminder: '群内提醒',
  poll: '投票',
  group_game: '群聊游戏',
  daily_summary: '每日总结',
}
