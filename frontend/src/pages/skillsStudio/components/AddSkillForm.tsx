import { Plus } from 'lucide-react'
import type { FormEvent } from 'react'
import type { SkillType } from '@/apis/skills/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Field, Input, Select, Textarea } from '@/components/ui/Field'
import { skillLabels } from '@/pages/skillsStudio/constants/skillLabels'

interface AddSkillFormProps {
  name: string
  skillType: SkillType
  instructions: string
  submitting: boolean
  error: string | null
  onNameChange: (value: string) => void
  onSkillTypeChange: (value: SkillType) => void
  onInstructionsChange: (value: string) => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

export function AddSkillForm(props: AddSkillFormProps) {
  return <form onSubmit={props.onSubmit}><Card className="sticky top-8 grid gap-5 p-6"><div><p className="text-xs font-semibold uppercase tracking-[0.18em] text-indigo-300">New skill</p><h2 className="mt-2 text-lg font-semibold text-white">添加技能</h2></div><Field label="技能名称"><Input value={props.name} onChange={(event) => props.onNameChange(event.target.value)} placeholder="例如：活动问答" /></Field><Field label="技能类型"><Select value={props.skillType} onChange={(event) => props.onSkillTypeChange(event.target.value as SkillType)}>{Object.entries(skillLabels).map(([value, label]) => <option key={value} value={value}>{label}</option>)}</Select></Field><Field label="执行说明"><Textarea value={props.instructions} onChange={(event) => props.onInstructionsChange(event.target.value)} placeholder="说明该技能应该怎样回答，以及未知时如何处理。" /></Field>{props.error ? <p className="text-sm text-rose-200">{props.error}</p> : null}<Button disabled={props.submitting || !props.name.trim() || !props.instructions.trim()}><Plus className="size-4" />{props.submitting ? '正在添加…' : '添加并启用'}</Button></Card></form>
}
