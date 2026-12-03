import type { BotPersona } from '@/apis/bots/objects'

export interface PersonaCheck { label: string; passed: boolean }

export function buildPersonaChecks(persona: BotPersona): PersonaCheck[] {
  return [
    { label: '有明确背景', passed: persona.background.trim().length >= 8 },
    { label: '性格可被感知', passed: persona.personality.trim().length >= 4 },
    { label: '说话方式具体', passed: persona.speakingStyle.trim().length >= 4 },
    { label: '群内职责清楚', passed: persona.groupRole.trim().length >= 4 },
    { label: '提示词包含边界', passed: /不|禁止|只|不能|避免/.test(persona.systemPrompt) },
  ]
}
