import { BarChart3, MessageCircleMore, Radio, type LucideIcon } from 'lucide-react'
import type { GetBotStatisticsResponse } from '@/apis/conversations/objects'

export interface StatisticMetric { label: string; value: number; note: string; icon: LucideIcon }

export function buildStatisticMetrics(statistics: GetBotStatisticsResponse): StatisticMetric[] {
  return [
    { label: '会话总数', value: statistics.totalConversations, note: '所有频道中的独立会话', icon: MessageCircleMore },
    { label: '消息总数', value: statistics.totalMessages, note: '用户、Bot 与系统消息合计', icon: BarChart3 },
    { label: '活跃部署', value: statistics.activeDeployments, note: 'Starting 或 Running 状态', icon: Radio },
  ]
}
