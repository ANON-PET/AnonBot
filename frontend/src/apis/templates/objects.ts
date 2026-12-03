import type { BotPersona } from '@/apis/bots/objects'

export type TemplateCategory = 'community' | 'study' | 'entertainment' | 'companion'

export interface BotTemplate {
  id: number
  name: string
  description: string
  previewImageUrl: string | null
  category: TemplateCategory
  defaultPersona: BotPersona
}

export interface ListBotTemplatesResponse {
  templates: BotTemplate[]
}
