import { Brain, Trash2 } from 'lucide-react'
import type { BotMemory } from '@/apis/conversations/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { formatDate } from '@/shared/functions/formatDate'

interface MemoryListProps {
  memories: BotMemory[]
  deletingId: number | null
  deleteError: string | null
  onDelete: (memoryId: number) => void
}

export function MemoryList({ memories, deletingId, deleteError, onDelete }: MemoryListProps) {
  if (memories.length === 0) {
    return <Card className="grid min-h-64 place-items-center p-8 text-center"><div><Brain className="mx-auto size-8 text-indigo-200" /><h2 className="mt-4 font-semibold text-white">还没有长期记忆</h2><p className="mt-2 max-w-md text-sm leading-6 text-slate-400">Web 沙盒累计 12 条尚未总结的消息后，会生成一条 Bot 级摘要。短期上下文仍使用最近 20 条消息。</p></div></Card>
  }

  return (
    <div className="grid gap-4">
      {memories.map((memory) => (
        <Card key={memory.id} className="p-5">
          <div className="flex items-start gap-4">
            <span className="grid size-10 shrink-0 place-items-center rounded-xl bg-indigo-300/10 text-indigo-200"><Brain className="size-5" /></span>
            <div className="min-w-0 flex-1">
              <div className="flex flex-wrap items-center gap-2 text-xs text-slate-500"><span>来源：对话摘要</span><span>·</span><span>范围：当前 Bot</span><span>·</span><span>{memory.visibility === 'owner_and_model' ? '创建者与模型可见' : '仅创建者可见'}</span></div>
              <p className="mt-3 whitespace-pre-wrap text-sm leading-6 text-slate-200">{memory.content}</p>
              <p className="mt-3 text-xs text-slate-600">{formatDate(memory.createdAt)}</p>
            </div>
            <Button variant="danger" disabled={deletingId === memory.id} onClick={() => onDelete(memory.id)}><Trash2 className="size-4" />{deletingId === memory.id ? '删除中…' : '删除'}</Button>
          </div>
        </Card>
      ))}
      {deleteError && <p className="rounded-xl border border-rose-400/15 bg-rose-400/[0.06] p-3 text-sm text-rose-200">{deleteError}</p>}
    </div>
  )
}
