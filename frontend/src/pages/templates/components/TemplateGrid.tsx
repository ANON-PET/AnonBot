import { ArrowRight, BookOpen, Gamepad2, HeartHandshake, Users, type LucideIcon } from 'lucide-react'
import { Link } from 'react-router-dom'
import type { BotTemplate, TemplateCategory } from '@/apis/templates/objects'
import { Card } from '@/components/ui/Card'

const categoryMeta: Record<TemplateCategory, { label: string; icon: LucideIcon; color: string }> = {
  community: { label: '社群协作', icon: Users, color: 'text-teal-200 bg-teal-400/10' },
  study: { label: '学习辅助', icon: BookOpen, color: 'text-sky-200 bg-sky-400/10' },
  entertainment: { label: '群聊互动', icon: Gamepad2, color: 'text-violet-200 bg-violet-400/10' },
  companion: { label: '陪伴角色', icon: HeartHandshake, color: 'text-rose-200 bg-rose-400/10' },
}

const categoryArtwork: Record<TemplateCategory, string> = {
  community: '/assets/companion/delighted.webp',
  study: '/assets/maid-atelier/plugin-icon.png',
  entertainment: '/assets/companion/determined.webp',
  companion: '/assets/companion/sleepy.webp',
}

export function TemplateGrid({ templates }: { templates: BotTemplate[] }) {
  return (
    <div className="grid gap-5 lg:grid-cols-2">
      {templates.map((template) => {
        const meta = categoryMeta[template.category]
        const Icon = meta.icon

        return (
          <Card key={template.id} className="group relative overflow-hidden p-6 transition hover:border-indigo-300/20">
            <img className="template-card__art" src={categoryArtwork[template.category]} alt="" />
            <div className="relative z-10">
              <div className="flex items-start justify-between gap-5"><span className={`grid size-12 shrink-0 place-items-center rounded-2xl ${meta.color}`}><Icon className="size-5" /></span><span className="rounded-full border border-white/[0.08] bg-slate-950/45 px-3 py-1 text-xs text-slate-400">{meta.label}</span></div>
              <h2 className="mt-6 text-xl font-semibold text-white">{template.name}</h2>
              <p className="mt-2 max-w-[78%] text-sm leading-6 text-slate-400">{template.description}</p>
              <div className="mt-5 grid gap-2 rounded-xl bg-black/25 p-4 text-xs leading-5 text-slate-300 backdrop-blur-sm"><p><span className="text-slate-500">性格：</span>{template.defaultPersona.personality}</p><p><span className="text-slate-500">职责：</span>{template.defaultPersona.groupRole}</p></div>
              <Link to={`/bots/new?templateId=${template.id}`} className="mt-6 inline-flex items-center gap-2 text-sm font-semibold text-indigo-300 transition group-hover:text-indigo-200">以此模板创建<ArrowRight className="size-4 transition group-hover:translate-x-1" /></Link>
            </div>
          </Card>
        )
      })}
    </div>
  )
}
