import type { BotDeployment } from '@/apis/deployments/objects'
import type { BotSkill } from '@/apis/skills/objects'

export type BotStatus = 'draft' | 'ready' | 'running' | 'stopped' | 'failed'

export interface BotPersona {
  background: string
  personality: string
  speakingStyle: string
  groupRole: string
  systemPrompt: string
}

export interface BotProfile {
  id: number
  ownerId: number
  templateId: number | null
  name: string
  avatarUrl: string | null
  persona: BotPersona
  status: BotStatus
  createdAt: string
}

export interface CreateBotResponse { bot: BotProfile }
export interface UpdateBotPersonaResponse { bot: BotProfile }
export interface ListMyBotsResponse { bots: BotProfile[] }
export interface DeleteBotResponse { deletedBotId: number }
export interface GenerateBotPersonaResponse { persona: BotPersona }

export interface GetBotDetailResponse {
  bot: BotProfile
  skills: BotSkill[]
  deployments: BotDeployment[]
  sandboxConversationId: number | null
}
