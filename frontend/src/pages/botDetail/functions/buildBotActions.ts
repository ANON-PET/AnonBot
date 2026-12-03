import { BrainCircuit, Cable, ChartNoAxesColumnIncreasing, MessageSquareText, Puzzle, LibraryBig, type LucideIcon } from 'lucide-react'
import type { GetBotDetailResponse } from '@/apis/bots/objects'

export interface BotAction {
  to: string
  label: string
  note: string
  icon: LucideIcon
  wide?: boolean
}

export function buildBotActions(detail: GetBotDetailResponse): BotAction[] {
  const enabledSkills = detail.skills.filter((skill) => skill.enabled).length
  return [
    { to: 'persona', label: '完善人设', note: '定义角色如何思考与表达', icon: BrainCircuit },
    { to: 'skills', label: '组合技能', note: `${detail.skills.length} 个技能，${enabledSkills} 个启用`, icon: Puzzle },
    { to: 'sandbox', label: '沙盒记录', note: '检查已保存的会话消息', icon: MessageSquareText },
    { to: 'memories', label: '长期记忆', note: '查看摘要、来源与可见性', icon: LibraryBig },
    { to: 'deploy', label: '部署配置', note: detail.deployments.length ? `${detail.deployments.length} 个部署记录` : '还没有创建部署', icon: Cable },
    { to: 'analytics', label: '运行统计', note: '会话、消息和活跃部署', icon: ChartNoAxesColumnIncreasing },
  ]
}
