import { Activity, Timer } from 'lucide-react'
import type { GetBotStatisticsResponse } from '@/apis/conversations/objects'
import { Card } from '@/components/ui/Card'
import { formatDate } from '@/shared/functions/formatDate'

export function StatisticExplanation({ statistics }: { statistics: GetBotStatisticsResponse }) {
  return <div className="grid gap-5 lg:grid-cols-[1fr_.7fr]"><Card className="p-6"><div className="flex items-center gap-3"><Activity className="size-5 text-indigo-300" /><h2 className="font-semibold text-white">数据解释</h2></div><div className="mt-6 grid gap-5 text-sm leading-6 text-slate-500"><p>没有会话数据并不等于统计失败。当前聊天写入适配器尚未接通，因此新 Bot 的会话与消息数应为 0。</p><p>活跃部署只统计 <code className="rounded bg-white/[0.05] px-1.5 py-0.5 text-indigo-200">starting</code> 与 <code className="rounded bg-white/[0.05] px-1.5 py-0.5 text-indigo-200">running</code>。Pending 配置不会被误算为运行中。</p></div></Card><Card className="p-6"><Timer className="size-5 text-amber-200" /><p className="mt-5 text-xs uppercase tracking-[0.16em] text-slate-600">最后活跃</p><p className="mt-2 text-lg font-semibold text-white">{formatDate(statistics.lastActiveAt)}</p><p className="mt-3 text-sm leading-6 text-slate-500">来自 Conversation.lastMessageAt 的最大值。</p></Card></div>
}
