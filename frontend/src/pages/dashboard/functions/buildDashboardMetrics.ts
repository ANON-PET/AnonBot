import { Bot, Radio, Sparkles, type LucideIcon } from 'lucide-react'
import type { BotProfile } from '@/apis/bots/objects'

export interface DashboardMetric {
  label: string
  value: number
  icon: LucideIcon
  note: string
}

export function buildDashboardMetrics(bots: BotProfile[]): DashboardMetric[] {
  const readyCount = bots.filter((bot) => bot.status === 'ready' || bot.status === 'running').length
  return [
    { label: '数字成员', value: bots.length, icon: Bot, note: '工作区中的 Bot 总数' },
    { label: '已就绪', value: readyCount, icon: Sparkles, note: '已完成核心人设' },
    { label: '运行中的 Bot', value: bots.filter((bot) => bot.status === 'running').length, icon: Radio, note: '状态来自已有 Bot 记录' },
  ]
}
