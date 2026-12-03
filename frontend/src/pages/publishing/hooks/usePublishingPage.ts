import { useEffect, useState, type FormEvent } from 'react'
import { ApproveQzonePostMessage } from '@/apis/publishing/ApproveQzonePostMessage'
import { CreateQzonePostMessage } from '@/apis/publishing/CreateQzonePostMessage'
import { DeleteQzonePostMessage } from '@/apis/publishing/DeleteQzonePostMessage'
import { ListQzonePostsMessage } from '@/apis/publishing/ListQzonePostsMessage'
import { GenerateQzonePostDraftMessage } from '@/apis/publishing/GenerateQzonePostDraftMessage'
import { ListMyBotsMessage } from '@/apis/bots/ListMyBotsMessage'
import type { QzoneVisibility } from '@/apis/publishing/objects'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'
import type { MutationState } from '@/shared/types/MutationState'

export function usePublishingPage() {
  const resource = useAsyncResource(() => new ListQzonePostsMessage().send(), [])
  const bots = useAsyncResource(() => new ListMyBotsMessage().send(), [])
  const [chosenBotId, setChosenBotId] = useState<number | null>(null)
  const eligibleBots = bots.state.status === 'ready' ? bots.state.value.bots.filter(bot => bot.status !== 'draft') : []
  const selectedBotId = chosenBotId !== null && eligibleBots.some(bot => bot.id === chosenBotId)
    ? chosenBotId : eligibleBots[0]?.id ?? null
  const [brief, setBrief] = useState('')
  const [generationState, setGenerationState] = useState<MutationState>({ status: 'idle' })
  const [content, setContent] = useState('')
  const [visibility, setVisibility] = useState<QzoneVisibility>('friends')
  const [scheduledAt, setScheduledAt] = useState('')
  const [busyId, setBusyId] = useState<number | null>(null)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function generate(): Promise<void> {
    if (selectedBotId === null || !brief.trim()) return
    if (content.trim() && !window.confirm('生成的新版本会替换当前正文，确定继续吗？')) return
    setGenerationState({ status: 'submitting' })
    try {
      const result = await new GenerateQzonePostDraftMessage(selectedBotId, brief.trim()).send()
      setContent(result.content)
      setGenerationState({ status: 'success', message: '已生成一版。你可以修改正文，再保存草稿。' })
    } catch (problem) {
      setGenerationState({ status: 'error', message: problem instanceof Error ? problem.message : '生成失败，请重试' })
    }
  }

  useEffect(() => {
    if (resource.state.status !== 'ready' ||
        !resource.state.value.posts.some(post => post.status === 'approved' || post.status === 'sending')) return
    const timer = window.setInterval(resource.reload, 30000)
    return () => window.clearInterval(timer)
  }, [resource.state, resource.reload])

  async function create(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    if (!content.trim() || !scheduledAt || Number.isNaN(new Date(scheduledAt).getTime())) {
      setError('请填写正文和发布时间')
      return
    }
    setSubmitting(true)
    setError(null)
    try {
      await new CreateQzonePostMessage(
        content.trim(), visibility, new Date(scheduledAt).toISOString(),
      ).send()
      setContent('')
      setGenerationState({ status: 'idle' })
      setScheduledAt('')
      resource.reload()
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '草稿保存失败')
    } finally {
      setSubmitting(false)
    }
  }

  async function approve(postId: number): Promise<void> {
    setBusyId(postId)
    setError(null)
    try {
      await new ApproveQzonePostMessage(postId).send()
      resource.reload()
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '确认失败')
    } finally {
      setBusyId(null)
    }
  }

  async function remove(postId: number): Promise<void> {
    setBusyId(postId)
    setError(null)
    try {
      await new DeleteQzonePostMessage(postId).send()
      resource.reload()
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '删除失败')
    } finally {
      setBusyId(null)
    }
  }

  return {
    resource,
    bots,
    generator: { selectedBotId, brief, state: generationState },
    form: { content, visibility, scheduledAt, submitting },
    busyId,
    error,
    actions: { setContent, setVisibility, setScheduledAt, setChosenBotId, setBrief, generate, create, approve, remove },
  }
}
