import { Activity, Bot, Boxes, MessageSquareText, Rocket, Sparkles, UserRoundPen, WandSparkles } from 'lucide-react'
import { Link } from 'react-router-dom'
import type { BotProfile, GetBotDetailResponse } from '@/apis/bots/objects'
import { Card } from '@/components/ui/Card'
import { buildJourneySteps, type JourneyStepStatus } from '@/pages/dashboard/functions/buildJourneySteps'
import type { AsyncState } from '@/shared/hooks/useAsyncResource'

const icons = [Boxes, Bot, UserRoundPen, WandSparkles, Sparkles, Rocket, Activity, MessageSquareText]
const statusLabels: Record<JourneyStepStatus, string> = {
  complete: '已完成', next: '下一步', available: '可查看', optional: '可选',
}

export function BuildJourney({ bots, selectedBotId, onChooseBot, journey }: {
  bots: BotProfile[]
  selectedBotId: number | null
  onChooseBot: (botId: number) => void
  journey: AsyncState<GetBotDetailResponse | null>
}) {
  const detail = journey.status === 'ready' ? journey.value : null
  const steps = detail ? buildJourneySteps(detail) : []

  return <section>
    <div className="mb-4 flex flex-wrap items-end justify-between gap-3">
      <div><p className="text-xs font-semibold uppercase tracking-[0.18em] text-indigo-300">Creation journey</p><h2 className="mt-2 text-lg font-semibold text-white">这个 Bot 的真实进度</h2><p className="mt-1 text-sm text-slate-400">完成标记来自当前保存的人设、技能、试聊和 QQ 连接记录。</p></div>
      {bots.length > 1 ? <label className="grid gap-1 text-xs text-slate-300">查看哪个 Bot<select className="ui-control min-h-10 min-w-40 px-3 text-sm text-white" value={selectedBotId ?? ''} onChange={(event) => onChooseBot(Number(event.target.value))}>{bots.map((bot) => <option key={bot.id} value={bot.id}>{bot.name}</option>)}</select></label> : null}
    </div>
    {bots.length === 0 ? <Card className="p-6 text-sm text-slate-300">创建第一个 Bot 后，这里会显示它的制作与连接进度。</Card> : null}
    {journey.status === 'loading' && bots.length > 0 ? <Card className="p-6 text-sm text-slate-300">正在读取 Bot 进度…</Card> : null}
    {journey.status === 'error' ? <Card className="p-6 text-sm text-rose-200">进度读取失败：{journey.message}</Card> : null}
    {steps.length > 0 ? <Card className="overflow-hidden p-2"><div className="grid sm:grid-cols-2 xl:grid-cols-4">{steps.map((step, index) => {
      const Icon = icons[index]
      return <Link key={step.label} to={step.path} className="journey-step" title={step.detail}>
        <span className="journey-step__number">{String(index + 1).padStart(2, '0')}</span><span className="journey-step__icon"><Icon className="size-4" /></span>
        <span className="min-w-0"><strong className="block text-sm font-semibold text-white">{step.label}</strong><span className="mt-1 block text-xs text-slate-400">{statusLabels[step.status]} · {step.detail}</span></span>
      </Link>
    })}</div></Card> : null}
  </section>
}
