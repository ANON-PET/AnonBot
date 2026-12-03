import { useState, type FormEvent } from 'react'
import { AddQzoneAllowedAccountMessage } from '@/apis/publishing/AddQzoneAllowedAccountMessage'
import { RemoveQzoneAllowedAccountMessage } from '@/apis/publishing/RemoveQzoneAllowedAccountMessage'
import { ListQzoneCommentsMessage } from '@/apis/publishing/ListQzoneCommentsMessage'
import { CreateQzoneCommentMessage } from '@/apis/publishing/CreateQzoneCommentMessage'
import { ApproveQzoneCommentMessage } from '@/apis/publishing/ApproveQzoneCommentMessage'
import { DeleteQzoneCommentMessage } from '@/apis/publishing/DeleteQzoneCommentMessage'
import { ListQzoneTargetPostsMessage } from '@/apis/publishing/ListQzoneTargetPostsMessage'
import { GetQzonePostDetailMessage } from '@/apis/publishing/GetQzonePostDetailMessage'
import type { QzoneCommentKind, QzoneRemotePostSummary, QzoneRemoteCommentSummary } from '@/apis/publishing/objects'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'

function qqNumber(raw: string): number | null {
  if (!/^[1-9]\d{4,14}$/.test(raw.trim())) return null
  const value = Number(raw.trim())
  return Number.isSafeInteger(value) ? value : null
}

export function useQzoneCommentPanel() {
  const resource = useAsyncResource(() => new ListQzoneCommentsMessage().send(), [])
  const [allowedQq, setAllowedQq] = useState('')
  const [kind, setKind] = useState<QzoneCommentKind>('own_reply')
  const [targetQq, setTargetQq] = useState('')
  const [postId, setPostId] = useState('')
  const [parentCommentId, setParentCommentId] = useState('')
  const [parentAuthorQq, setParentAuthorQq] = useState('')
  const [content, setContent] = useState('')
  const [scheduledAt, setScheduledAt] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [checkedIds, setCheckedIds] = useState<number[]>([])
  const [remotePosts, setRemotePosts] = useState<QzoneRemotePostSummary[]>([])
  const [remoteComments, setRemoteComments] = useState<QzoneRemoteCommentSummary[]>([])
  const [remoteStatus, setRemoteStatus] = useState<'idle' | 'loading' | 'ready' | 'error'>('idle')
  const data = resource.state.status === 'ready' ? resource.state.value : null

  async function browsePosts(): Promise<void> {
    const target = kind === 'own_reply' ? data?.publisherAccount ?? qqNumber(targetQq) : qqNumber(targetQq)
    if (target === null) { setError('先选择发布 QQ 或白名单 QQ'); return }
    setRemoteStatus('loading'); setError(null); setRemoteComments([])
    setPostId(''); setParentCommentId(''); setParentAuthorQq('')
    try {
      const response = await new ListQzoneTargetPostsMessage(target).send()
      setRemotePosts(response.posts); setRemoteStatus('ready')
    } catch (problem) {
      setRemoteStatus('error'); setError(problem instanceof Error ? problem.message : '读取说说失败')
    }
  }

  async function choosePost(selectedPostId: string): Promise<void> {
    const target = kind === 'own_reply' ? data?.publisherAccount ?? qqNumber(targetQq) : qqNumber(targetQq)
    if (target === null) return
    setPostId(selectedPostId); setParentCommentId(''); setParentAuthorQq('')
    setRemoteComments([]); setRemoteStatus('loading'); setError(null)
    try {
      const response = await new GetQzonePostDetailMessage(target, selectedPostId).send()
      setRemoteComments(response.comments); setRemoteStatus('ready')
    } catch (problem) {
      setRemoteStatus('error'); setError(problem instanceof Error ? problem.message : '读取评论失败')
    }
  }

  function chooseParent(comment: QzoneRemoteCommentSummary): void {
    setParentCommentId(comment.commentId)
    setParentAuthorQq(String(comment.authorUin))
  }

  function changeKind(value: QzoneCommentKind): void {
    setKind(value); setPostId(''); setParentCommentId(''); setParentAuthorQq('')
    setRemotePosts([]); setRemoteComments([]); setRemoteStatus('idle')
  }

  function changeTarget(value: string): void {
    setTargetQq(value); setPostId(''); setParentCommentId(''); setParentAuthorQq('')
    setRemotePosts([]); setRemoteComments([]); setRemoteStatus('idle')
  }

  async function addAllowed(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    const value = qqNumber(allowedQq)
    if (value === null) { setError('请输入有效的 QQ 数字号'); return }
    setBusy(true); setError(null)
    try {
      await new AddQzoneAllowedAccountMessage(value).send()
      setAllowedQq(''); resource.reload()
    } catch (problem) { setError(problem instanceof Error ? problem.message : '添加白名单失败') }
    finally { setBusy(false) }
  }

  async function removeAllowed(value: number): Promise<void> {
    setBusy(true); setError(null)
    try { await new RemoveQzoneAllowedAccountMessage(value).send(); resource.reload() }
    catch (problem) { setError(problem instanceof Error ? problem.message : '移除白名单失败') }
    finally { setBusy(false) }
  }

  async function create(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    const target = kind === 'own_reply' ? data?.publisherAccount ?? qqNumber(targetQq) : qqNumber(targetQq)
    const parentAuthor = kind === 'allowed_comment' ? null : qqNumber(parentAuthorQq)
    if (target === null || !postId.trim() || !content.trim() || !scheduledAt ||
        Number.isNaN(new Date(scheduledAt).getTime()) ||
        (kind !== 'allowed_comment' && (!parentCommentId.trim() || parentAuthor === null))) {
      setError('请填写目标 QQ、说说 ID、评论内容和时间；回复还需一级评论 ID 与作者 QQ')
      return
    }
    setBusy(true); setError(null)
    try {
      await new CreateQzoneCommentMessage(kind, target, postId.trim(),
        kind === 'allowed_comment' ? null : parentCommentId.trim(), parentAuthor,
        content.trim(), new Date(scheduledAt).toISOString()).send()
      setContent(''); setPostId(''); setParentCommentId(''); setParentAuthorQq('')
      resource.reload()
    } catch (problem) { setError(problem instanceof Error ? problem.message : '评论草稿保存失败') }
    finally { setBusy(false) }
  }

  async function approve(id: number): Promise<void> {
    if (!checkedIds.includes(id)) return
    setBusy(true); setError(null)
    try {
      await new ApproveQzoneCommentMessage(id).send()
      setCheckedIds((current) => current.filter((value) => value !== id))
      resource.reload()
    } catch (problem) { setError(problem instanceof Error ? problem.message : '审核失败') }
    finally { setBusy(false) }
  }

  async function remove(id: number): Promise<void> {
    setBusy(true); setError(null)
    try { await new DeleteQzoneCommentMessage(id).send(); resource.reload() }
    catch (problem) { setError(problem instanceof Error ? problem.message : '删除失败') }
    finally { setBusy(false) }
  }

  return {
    resource, data, busy, error, remotePosts, remoteComments, remoteStatus,
    form: { allowedQq, kind, targetQq, postId, parentCommentId, parentAuthorQq, content, scheduledAt },
    checkedIds,
    actions: { setAllowedQq, setKind: changeKind, setTargetQq: changeTarget, setPostId, setParentCommentId,
      setParentAuthorQq, setContent, setScheduledAt, setCheckedIds, addAllowed,
      removeAllowed, browsePosts, choosePost, chooseParent, create, approve, remove },
  }
}
