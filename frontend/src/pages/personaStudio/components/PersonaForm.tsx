import { Save, Sparkles } from 'lucide-react'
import type { FormEvent } from 'react'
import { Link } from 'react-router-dom'
import type { BotPersona } from '@/apis/bots/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { FeedbackMessage } from '@/components/ui/FeedbackMessage'
import { Field, Textarea } from '@/components/ui/Field'
import type { MutationState } from '@/shared/types/MutationState'

interface PersonaFormProps {
  persona: BotPersona
  saveState: MutationState
  generationBrief: string
  generationState: MutationState
  onChange: <Key extends keyof BotPersona>(key: Key, value: BotPersona[Key]) => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
  onGenerationBriefChange: (value: string) => void
  onGenerateDraft: () => void
}

export function PersonaForm({ persona, saveState, generationBrief, generationState, onChange, onSubmit, onGenerationBriefChange, onGenerateDraft }: PersonaFormProps) {
  const saving = saveState.status === 'submitting'
  const generating = generationState.status === 'submitting'

  return (
    <form onSubmit={onSubmit}>
      <Card className="grid gap-6 p-6 sm:p-7">
        <section className="grid gap-4 rounded-2xl border border-indigo-300/15 bg-indigo-300/[0.045] p-5">
          <div><h2 className="flex items-center gap-2 font-semibold text-white"><Sparkles className="size-4 text-indigo-200" />AI 人设草案</h2><p className="mt-1 text-sm leading-6 text-slate-400">描述角色目标，DeepSeek 会生成五个强类型字段的草案；你确认后再保存。此功能使用独立的平台辅助 Key。</p><Link to="/connections" className="mt-2 inline-block text-sm text-cyan-200">查看 Key 配置步骤与状态 →</Link></div>
          <Field label="你希望它成为怎样的群成员？"><Textarea value={generationBrief} onChange={(event) => onGenerationBriefChange(event.target.value)} maxLength={2000} placeholder="例如：一只活泼但不刷屏的 QQ 鲸鱼娘，负责欢迎新人、总结讨论，并在不确定时明确说不知道。" /></Field>
          <FeedbackMessage state={generationState} />
          <Button type="button" variant="secondary" disabled={generating} onClick={onGenerateDraft}><Sparkles className="size-4" />{generating ? '正在生成…' : '生成草案'}</Button>
        </section>
        <Field label="角色背景" hint="它知道什么、来自哪里、熟悉哪些群内信息。"><Textarea value={persona.background} onChange={(event) => onChange('background', event.target.value)} maxLength={1000} /></Field>
        <Field label="性格特点"><Textarea value={persona.personality} onChange={(event) => onChange('personality', event.target.value)} maxLength={1000} /></Field>
        <Field label="说话风格"><Textarea value={persona.speakingStyle} onChange={(event) => onChange('speakingStyle', event.target.value)} maxLength={1000} /></Field>
        <Field label="群内职责"><Textarea value={persona.groupRole} onChange={(event) => onChange('groupRole', event.target.value)} maxLength={1000} /></Field>
        <Field label="系统提示词" hint="说明它应该做什么，也要明确什么不能做。"><Textarea className="min-h-40" value={persona.systemPrompt} onChange={(event) => onChange('systemPrompt', event.target.value)} maxLength={4000} /></Field>
        <FeedbackMessage state={saveState} />
        <Button disabled={saving}><Save className="size-4" />{saving ? '正在保存…' : '保存人设'}</Button>
      </Card>
    </form>
  )
}
