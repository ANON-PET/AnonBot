import { ArrowRight } from 'lucide-react'
import type { FormEvent } from 'react'
import type { BotTemplate } from '@/apis/templates/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Field, Input, Select } from '@/components/ui/Field'

interface CreateBotFormProps {
  templates: BotTemplate[]
  templateId: number | null
  name: string
  avatarUrl: string
  submitting: boolean
  error: string | null
  onTemplateChange: (value: number | null) => void
  onNameChange: (value: string) => void
  onAvatarUrlChange: (value: string) => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

export function CreateBotForm(props: CreateBotFormProps) {
  return (
    <form onSubmit={props.onSubmit}>
      <Card className="grid gap-6 p-6 sm:p-7">
        <Field label="Bot 模板" hint="也可以不选模板，从空白人设开始。"><Select value={props.templateId ?? ''} onChange={(event) => props.onTemplateChange(event.target.value ? Number(event.target.value) : null)}><option value="">空白角色</option>{props.templates.map((template) => <option key={template.id} value={template.id}>{template.name}</option>)}</Select></Field>
        <Field label="成员名称"><Input value={props.name} onChange={(event) => props.onNameChange(event.target.value)} placeholder="例如：迎新小助手" /></Field>
        <Field label="头像 URL" hint="可选。后续前端素材功能完成后可以替换。"><Input value={props.avatarUrl} onChange={(event) => props.onAvatarUrlChange(event.target.value)} placeholder="https://…" type="url" /></Field>
        {props.error ? <p className="rounded-xl border border-rose-400/15 bg-rose-400/[0.06] p-3 text-sm text-rose-200">{props.error}</p> : null}
        <Button disabled={props.submitting || !props.name.trim()}>{props.submitting ? '正在创建…' : '创建并设计人设'}<ArrowRight className="size-4" /></Button>
      </Card>
    </form>
  )
}
