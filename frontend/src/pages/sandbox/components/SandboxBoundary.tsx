import { Cloud, DatabaseZap, Laptop, Sparkles } from 'lucide-react'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { FeedbackMessage } from '@/components/ui/FeedbackMessage'
import type { MutationState } from '@/shared/types/MutationState'

export function SandboxBoundary({ botId, summaryState, onSummarize }: { botId: number; summaryState: MutationState; onSummarize: () => void }) {
  return (
    <Card className="sandbox-boundary relative overflow-hidden p-6">
      <img className="sandbox-boundary__maid" src="/assets/companion/sleepy.webp" alt="" />
      <div className="relative z-10 w-full pb-12">
        <p className="text-xs font-semibold uppercase tracking-[0.16em] text-teal-200">Bot #{botId}</p>
        <h2 className="mt-3 font-semibold text-white">真实模型边界</h2>
        <p className="mt-2 text-sm leading-6 text-slate-400">人设、已启用技能与最近 20 条消息会在后端组合，密钥不会发送到浏览器。</p>
        <div className="mt-6 grid gap-3 text-sm">
          <BoundaryItem icon={Cloud} title="DeepSeek" text="通过后端环境变量启用云端模型接口。" />
          <BoundaryItem icon={Laptop} title="Ollama" text="只整理较早消息；失败时保留原始上下文，不接管最终回答。" />
          <BoundaryItem icon={DatabaseZap} title="防重复与重试" text="ClientRequestId 去重，同一失败请求最多安全重试三次。" />
        </div>
        <div className="mt-5 grid gap-3">
          <Button variant="secondary" disabled={summaryState.status === 'submitting'} onClick={onSummarize}><Sparkles className="size-4" />{summaryState.status === 'submitting' ? '正在整理…' : '结束本轮并整理记忆'}</Button>
          <FeedbackMessage state={summaryState} />
        </div>
      </div>
    </Card>
  )
}

function BoundaryItem({ icon: Icon, title, text }: { icon: typeof Cloud; title: string; text: string }) {
  return (
    <div className="rounded-xl border border-white/[0.08] bg-black/15 p-3">
      <div className="flex items-center gap-2 text-slate-200"><Icon className="size-4 text-indigo-200" /><strong>{title}</strong></div>
      <p className="mt-1.5 text-xs leading-5 text-slate-500">{text}</p>
    </div>
  )
}
