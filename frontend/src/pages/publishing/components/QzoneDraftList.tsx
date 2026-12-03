import { useState } from 'react'
import { Check, Trash2 } from 'lucide-react'
import type { QzonePostDraft, QzonePostStatus } from '@/apis/publishing/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { formatDate } from '@/shared/functions/formatDate'

const statusLabels: Record<QzonePostStatus, string> = {
  draft: '待你审核',
  approved: '已确认，等待发送',
  sending: '发送中，请勿重试',
  published: 'SnowLuma 已确认发布',
  failed: '结果未确认，先去 QQ 空间核对',
}

export function QzoneDraftList({ posts, busyId, onApprove, onDelete }: {
  posts: QzonePostDraft[]
  busyId: number | null
  onApprove: (id: number) => void
  onDelete: (id: number) => void
}) {
  if (posts.length === 0) return <Card className="p-8 text-center text-slate-300">还没有空间说说草稿。</Card>
  return <div className="grid gap-4">{posts.map(post =>
    <DraftCard key={post.id} post={post} busy={busyId === post.id} onApprove={onApprove} onDelete={onDelete} />
  )}</div>
}

function DraftCard({ post, busy, onApprove, onDelete }: {
  post: QzonePostDraft
  busy: boolean
  onApprove: (id: number) => void
  onDelete: (id: number) => void
}) {
  const [checked, setChecked] = useState(false)
  return <Card className="grid gap-4 p-5">
    <div className="flex flex-wrap items-center justify-between gap-2"><span className="text-sm font-semibold text-cyan-200">{statusLabels[post.status]}</span><span className="text-xs text-slate-400">计划：{formatDate(post.scheduledAt)}</span></div>
    <p className="whitespace-pre-wrap text-sm leading-7 text-slate-100">{post.content}</p>
    <p className="text-xs text-slate-400">范围：{post.visibility === 'everyone' ? '所有人' : post.visibility === 'friends' ? '好友' : '仅自己'}{post.remoteTid ? ` · 帖子 ID：${post.remoteTid}` : ''}</p>
    {post.failureReason ? <p className="text-xs text-amber-200">{post.failureReason}</p> : null}
    {post.status === 'draft' ? <label className="flex items-center gap-2 text-sm text-slate-200"><input type="checkbox" checked={checked} onChange={event => setChecked(event.target.checked)} />我已核对正文、可见范围和时间，同意到时由系统发布</label> : null}
    <div className="flex flex-wrap gap-2">
      {post.status === 'draft' ? <Button disabled={!checked || busy} onClick={() => onApprove(post.id)}><Check className="size-4" />确认这条草稿</Button> : null}
      {post.status === 'draft' || post.status === 'approved' || post.status === 'failed' ? <Button variant="danger" disabled={busy} onClick={() => onDelete(post.id)}><Trash2 className="size-4" />删除</Button> : null}
    </div>
  </Card>
}
