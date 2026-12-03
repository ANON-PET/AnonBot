import { ArrowRight, Bot, Trash2 } from 'lucide-react'
import { Link } from 'react-router-dom'
import type { BotProfile } from '@/apis/bots/objects'
import { Card } from '@/components/ui/Card'
import { StatusBadge } from '@/components/ui/StatusBadge'
import { formatDate } from '@/shared/functions/formatDate'

interface BotGalleryProps {
  bots: BotProfile[]
  pendingDeleteBotId: number | null
  deletingBotId: number | null
  deleteError: string | null
  onRequestDelete: (botId: number) => void
  onCancelDelete: () => void
  onDelete: (botId: number) => void
}

export function BotGallery({
  bots,
  pendingDeleteBotId,
  deletingBotId,
  deleteError,
  onRequestDelete,
  onCancelDelete,
  onDelete,
}: BotGalleryProps) {
  return (
    <section>
      <div className="mb-4 flex items-center justify-between"><div><h2 className="text-lg font-semibold text-white">你的数字成员</h2><p className="mt-1 text-sm text-slate-500">继续完成下一步，或回到某个成员的控制台。</p></div><span className="text-xs text-slate-600">{bots.length} 个项目</span></div>
      {bots.length === 0 ? (
        <Card className="relative min-h-72 overflow-hidden p-8"><img className="bot-gallery__maid" src="/assets/maid-atelier/checklist-maid.webp" alt="拿着清单的鲸鱼女仆" /><div className="relative z-10 flex min-h-56 max-w-lg flex-col justify-center"><span className="grid size-12 place-items-center rounded-2xl bg-indigo-400/10 text-indigo-200"><Bot /></span><h3 className="mt-5 text-xl font-semibold text-white">从第一个角色开始</h3><p className="mt-2 text-sm leading-6 text-slate-400">工坊助手已经准备好清单。选择一个模板，再为它命名并定义群内职责。</p><Link to="/templates" className="mt-5 inline-flex w-fit items-center gap-2 text-sm font-semibold text-indigo-300">选择模板<ArrowRight className="size-4" /></Link></div></Card>
      ) : (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {bots.map((bot) => (
            <Card key={bot.id} className="group flex h-full flex-col p-5 transition hover:-translate-y-0.5 hover:border-indigo-300/20">
              <Link to={`/bots/${bot.id}`} className="flex-1">
                <div className="flex items-start justify-between"><span className="grid size-11 place-items-center rounded-2xl bg-gradient-to-br from-indigo-400/20 to-teal-300/10 text-indigo-200"><Bot className="size-5" /></span><StatusBadge value={bot.status} /></div>
                <h3 className="mt-5 text-lg font-semibold text-white group-hover:text-indigo-200">{bot.name}</h3>
                <p className="mt-2 line-clamp-2 text-sm leading-6 text-slate-500">{bot.persona.groupRole || '还没有定义群内职责'}</p>
              </Link>
              <div className="mt-6 border-t border-white/[0.06] pt-4">
                {pendingDeleteBotId === bot.id ? (
                  <div className="grid gap-3">
                    <p className="text-xs leading-5 text-rose-200">删除后，人设、技能、部署、对话和记忆都会一并删除。</p>
                    <div className="flex gap-2">
                      <button className="rounded-lg bg-rose-400/15 px-3 py-2 text-xs font-semibold text-rose-200" disabled={deletingBotId === bot.id} onClick={() => onDelete(bot.id)}>{deletingBotId === bot.id ? '删除中…' : '确认删除'}</button>
                      <button className="rounded-lg px-3 py-2 text-xs text-slate-400 hover:bg-white/[0.05]" onClick={onCancelDelete}>取消</button>
                    </div>
                    {deleteError && <p className="text-xs text-rose-300">{deleteError}</p>}
                  </div>
                ) : (
                  <div className="flex items-center justify-between text-xs text-slate-600">
                    <span>{formatDate(bot.createdAt)}</span>
                    <div className="flex items-center gap-3">
                      <button className="rounded-lg p-2 text-slate-600 hover:bg-rose-400/10 hover:text-rose-300" aria-label={`删除 ${bot.name}`} onClick={() => onRequestDelete(bot.id)}><Trash2 className="size-4" /></button>
                      <Link to={`/bots/${bot.id}`} aria-label={`打开 ${bot.name}`}><ArrowRight className="size-4 transition group-hover:translate-x-1 group-hover:text-indigo-300" /></Link>
                    </div>
                  </div>
                )}
              </div>
            </Card>
          ))}
        </div>
      )}
    </section>
  )
}
