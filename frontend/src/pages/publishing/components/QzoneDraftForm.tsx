import { CalendarClock } from 'lucide-react'
import type { FormEvent } from 'react'
import type { QzoneVisibility } from '@/apis/publishing/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Field, Input, Select, Textarea } from '@/components/ui/Field'

interface QzoneDraftFormProps {
  content: string
  visibility: QzoneVisibility
  scheduledAt: string
  submitting: boolean
  onContentChange: (value: string) => void
  onVisibilityChange: (value: QzoneVisibility) => void
  onScheduledAtChange: (value: string) => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

export function QzoneDraftForm(props: QzoneDraftFormProps) {
  return <form onSubmit={props.onSubmit}><Card className="grid gap-5 p-6">
    <div><h2 className="text-lg font-semibold text-white">编辑并保存说说</h2><p className="mt-2 text-sm leading-6 text-slate-300">上方生成的内容可以在这里修改，也可以直接手写。保存后仍需逐条确认，到设定时间才会尝试发布。</p></div>
    <Field label="说说正文" hint="目前支持纯文字，最多 2000 字。"><Textarea value={props.content} maxLength={2000} className="min-h-40" onChange={event => props.onContentChange(event.target.value)} placeholder="想分享的内容…" /></Field>
    <Field label="可见范围"><Select value={props.visibility} onChange={event => props.onVisibilityChange(event.target.value as QzoneVisibility)}><option value="friends">好友可见</option><option value="everyone">所有人可见</option><option value="only_me">仅自己可见</option></Select></Field>
    <Field label="计划发布时间" hint="按这台电脑的本地时间填写；到时后由正在运行的后端发送。"><Input type="datetime-local" required value={props.scheduledAt} onChange={event => props.onScheduledAtChange(event.target.value)} /></Field>
    <Button disabled={!props.content.trim() || !props.scheduledAt || props.submitting}><CalendarClock className="size-4" />{props.submitting ? '保存中…' : '保存草稿'}</Button>
  </Card></form>
}
