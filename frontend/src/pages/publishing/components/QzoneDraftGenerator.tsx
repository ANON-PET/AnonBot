import type { BotProfile } from '@/apis/bots/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Field, Select, Textarea } from '@/components/ui/Field'
import type { MutationState } from '@/shared/types/MutationState'

export function QzoneDraftGenerator({
  bots,
  selectedBotId,
  brief,
  state,
  onBotChange,
  onBriefChange,
  onGenerate,
}: {
  bots: BotProfile[]
  selectedBotId: number | null
  brief: string
  state: MutationState
  onBotChange: (value: number) => void
  onBriefChange: (value: string) => void
  onGenerate: () => void
}) {
  const eligible = bots.filter(bot => bot.status !== 'draft')
  return <Card className="grid gap-4 p-6">
    <div>
      <h2 className="text-lg font-semibold text-white">让 Bot 写一版</h2>
      <p className="mt-2 text-sm leading-6 text-slate-300">选择已完成人设的 Bot，写下主题或想法。生成结果只填入下方编辑框，不会自动保存或发布。</p>
    </div>
    <Field label="用哪个 Bot 的人设">
      <Select value={selectedBotId ?? ''} onChange={(event) => onBotChange(Number(event.target.value))} disabled={eligible.length === 0}>
        {eligible.length === 0 ? <option value="">还没有可用的 Bot</option> : eligible.map(bot => <option key={bot.id} value={bot.id}>{bot.name}</option>)}
      </Select>
    </Field>
    <Field label="内容提示" hint="写主题、语气或希望包含的要点；最多 1000 字。">
      <Textarea maxLength={1000} value={brief} onChange={(event) => onBriefChange(event.target.value)} placeholder="例如：今天想分享一件让人开心的小事，语气活泼一点。" />
    </Field>
    <div>
      <Button type="button" disabled={state.status === 'submitting' || selectedBotId === null || !brief.trim()} onClick={onGenerate}>
        {state.status === 'submitting' ? '生成中…' : state.status === 'success' ? '换一版' : '生成草稿'}
      </Button>
    </div>
    {state.status === 'success' ? <p role="status" className="text-sm text-emerald-200">{state.message}</p> : null}
    {state.status === 'error' ? <p role="alert" className="text-sm text-rose-200">{state.message}</p> : null}
  </Card>
}
