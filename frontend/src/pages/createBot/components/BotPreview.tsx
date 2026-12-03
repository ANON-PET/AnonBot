import { Bot, WandSparkles } from 'lucide-react'
import type { BotTemplate } from '@/apis/templates/objects'
import { Card } from '@/components/ui/Card'

export function BotPreview({ name, template }: { name: string; template?: BotTemplate }) {
  return (
    <Card className="relative overflow-hidden p-7">
      <div className="absolute -right-14 -top-14 size-40 rounded-full bg-indigo-500/10 blur-2xl" />
      <span className="grid size-12 place-items-center rounded-2xl bg-indigo-400/10 text-indigo-200">{template ? <WandSparkles /> : <Bot />}</span>
      <p className="mt-6 text-xs uppercase tracking-[0.18em] text-slate-600">角色预览</p>
      <h2 className="mt-2 text-xl font-semibold text-white">{name || template?.name || '未命名成员'}</h2>
      <p className="mt-3 text-sm leading-6 text-slate-500">{template?.description ?? '从空白人设开始，逐项定义它在群里的行为。'}</p>
      {template ? <div className="mt-6 grid gap-3 border-t border-white/[0.07] pt-5 text-sm"><p className="text-slate-400"><span className="text-slate-600">性格 · </span>{template.defaultPersona.personality}</p><p className="text-slate-400"><span className="text-slate-600">职责 · </span>{template.defaultPersona.groupRole}</p></div> : null}
    </Card>
  )
}
