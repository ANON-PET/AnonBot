import { ArrowRight } from 'lucide-react'
import { Link } from 'react-router-dom'
import { Card } from '@/components/ui/Card'
import type { BotAction } from '@/pages/botDetail/functions/buildBotActions'

export function BotActionGrid({ actions }: { actions: BotAction[] }) {
  return <div className="grid gap-4 sm:grid-cols-2">{actions.map(({ to, label, note, icon: Icon, wide }) => <Link key={to} to={to} className={wide ? 'sm:col-span-2' : ''}><Card className="group flex h-full items-start gap-4 p-5 transition hover:border-indigo-300/20"><span className="grid size-10 shrink-0 place-items-center rounded-xl bg-white/[0.045] text-indigo-200"><Icon className="size-5" /></span><div className="min-w-0 flex-1"><h2 className="font-semibold text-white">{label}</h2><p className="mt-1 text-sm leading-5 text-slate-500">{note}</p></div><ArrowRight className="mt-2 size-4 text-slate-700 transition group-hover:translate-x-1 group-hover:text-indigo-300" /></Card></Link>)}</div>
}
