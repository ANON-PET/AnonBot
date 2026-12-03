import { Bot } from 'lucide-react'
import type { BotProfile } from '@/apis/bots/objects'
import { Card } from '@/components/ui/Card'
import { formatDate } from '@/shared/functions/formatDate'

export function BotProfileCard({ bot }: { bot: BotProfile }) {
  return <Card className="p-6"><div className="flex items-center gap-4"><span className="grid size-14 place-items-center rounded-2xl bg-gradient-to-br from-indigo-400/20 to-teal-300/10 text-indigo-200"><Bot /></span><div><p className="font-semibold text-white">成员档案</p><p className="mt-1 text-xs text-slate-600">创建于 {formatDate(bot.createdAt)}</p></div></div><dl className="mt-7 grid gap-5 text-sm"><div><dt className="text-xs uppercase tracking-[0.14em] text-slate-600">背景</dt><dd className="mt-2 leading-6 text-slate-300">{bot.persona.background || '未填写'}</dd></div><div><dt className="text-xs uppercase tracking-[0.14em] text-slate-600">性格</dt><dd className="mt-2 leading-6 text-slate-300">{bot.persona.personality || '未填写'}</dd></div><div><dt className="text-xs uppercase tracking-[0.14em] text-slate-600">说话方式</dt><dd className="mt-2 leading-6 text-slate-300">{bot.persona.speakingStyle || '未填写'}</dd></div></dl></Card>
}
