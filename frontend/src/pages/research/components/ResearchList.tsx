import { ExternalLink, Library, Trash2 } from 'lucide-react'
import type { ResearchItem } from '@/apis/research/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { platformLabels } from '@/pages/research/constants/platformLabels'
import { formatDate } from '@/shared/functions/formatDate'

export function ResearchList({ items, deletingId, onDelete }: { items: ResearchItem[]; deletingId: number | null; onDelete: (itemId: number) => void }) {
  if (items.length === 0) return <Card className="grid min-h-64 place-items-center p-8 text-center"><div><Library className="mx-auto size-8 text-cyan-200" /><h2 className="mt-4 font-semibold text-white">还没有资料卡</h2><p className="mt-2 text-sm text-slate-400">先整理一条 B站、小黑盒或抖音公开内容。</p></div></Card>
  return <div className="grid gap-4">{items.map((item) => <Card key={item.id} className="p-5"><div className="flex items-start gap-4"><div className="min-w-0 flex-1"><div className="flex flex-wrap items-center gap-2 text-xs text-slate-500"><span>{platformLabels[item.platform]}</span><span>·</span><span>{formatDate(item.createdAt)}</span></div><h2 className="mt-2 font-semibold text-white">{item.title}</h2><p className="mt-3 whitespace-pre-wrap text-sm leading-6 text-slate-300">{item.summary}</p><a className="mt-4 inline-flex items-center gap-1.5 text-xs text-cyan-300 hover:text-cyan-200" href={item.sourceUrl} target="_blank" rel="noreferrer">打开原始链接<ExternalLink className="size-3.5" /></a></div><Button variant="danger" disabled={deletingId === item.id} onClick={() => onDelete(item.id)}><Trash2 className="size-4" />{deletingId === item.id ? '删除中…' : '删除'}</Button></div></Card>)}</div>
}
