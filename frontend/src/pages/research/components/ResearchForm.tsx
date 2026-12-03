import { BookOpenCheck, ScanSearch } from 'lucide-react'
import type { FormEvent } from 'react'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Field, Input, Textarea } from '@/components/ui/Field'

interface ResearchFormProps {
  sourceUrl: string
  title: string
  sourceText: string
  submitting: boolean
  inspecting: boolean
  error: string | null
  onSourceUrlChange: (value: string) => void
  onTitleChange: (value: string) => void
  onSourceTextChange: (value: string) => void
  onInspect: () => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

export function ResearchForm(props: ResearchFormProps) {
  const ready = props.sourceUrl.trim() && props.title.trim() && props.sourceText.trim()
  return (
    <form onSubmit={props.onSubmit}>
      <Card className="grid gap-5 p-6">
        <div><h2 className="font-semibold text-white">整理一条公开资料</h2><p className="mt-1 text-sm leading-6 text-slate-400">粘贴你在页面中实际看到的标题和正文。模型只整理这些内容，不会假装已经浏览或观看。</p></div>
        <Field label="平台链接" hint="仅接受 bilibili.com / b23.tv、xiaoheihe.cn 和 douyin.com 的 HTTPS 链接。"><Input type="url" value={props.sourceUrl} onChange={(event) => props.onSourceUrlChange(event.target.value)} placeholder="https://www.bilibili.com/video/…" /></Field>
        <Button type="button" variant="secondary" disabled={!props.sourceUrl.trim() || props.inspecting} onClick={props.onInspect}><ScanSearch className="size-4" />{props.inspecting ? '读取中…' : '读取公开标题、简介与作者'}</Button>
        <p className="-mt-3 text-xs leading-5 text-slate-500">B站与小黑盒会尝试读取公开 HTML 元数据；抖音必须在本机已登录浏览器中手动复制可见内容，系统不会读取 Cookie。</p>
        <Field label="标题"><Input value={props.title} maxLength={200} onChange={(event) => props.onTitleChange(event.target.value)} placeholder="复制页面标题" /></Field>
        <Field label="可见内容" hint="可以是简介、字幕、帖子正文或浏览器中能看到的文字，最多 6000 字；内容会发送给当前配置的主模型生成摘要。"><Textarea className="min-h-52" value={props.sourceText} maxLength={6000} onChange={(event) => props.onSourceTextChange(event.target.value)} placeholder="把需要整理的文字粘贴到这里…" /></Field>
        {props.error ? <p className="rounded-xl border border-rose-400/15 bg-rose-400/[0.06] p-3 text-sm text-rose-200">{props.error}</p> : null}
        <Button disabled={!ready || props.submitting}><BookOpenCheck className="size-4" />{props.submitting ? '正在整理…' : '生成摘要并保存'}</Button>
      </Card>
    </form>
  )
}
