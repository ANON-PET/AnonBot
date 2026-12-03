import { useState, type FormEvent } from 'react'
import { UpsertResearchMentionProfileMessage } from '@/apis/research/UpsertResearchMentionProfileMessage'
import { DeleteResearchMentionProfileMessage } from '@/apis/research/DeleteResearchMentionProfileMessage'
import { ListResearchMentionsMessage } from '@/apis/research/ListResearchMentionsMessage'
import { ListResearchWatchesMessage } from '@/apis/research/ListResearchWatchesMessage'
import { CreateResearchMentionDraftMessage } from '@/apis/research/CreateResearchMentionDraftMessage'
import { UpdateResearchMentionDraftMessage } from '@/apis/research/UpdateResearchMentionDraftMessage'
import { ApproveResearchMentionDraftMessage } from '@/apis/research/ApproveResearchMentionDraftMessage'
import { DeleteResearchMentionDraftMessage } from '@/apis/research/DeleteResearchMentionDraftMessage'
import type { ResearchMentionDraft } from '@/apis/research/objects'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'

export function useResearchMentionPanel() {
  const mentions = useAsyncResource(() => new ListResearchMentionsMessage().send(), [])
  const discoveries = useAsyncResource(() => new ListResearchWatchesMessage().send(), [])
  const [platform, setPlatform] = useState<'bilibili' | 'heybox'>('bilibili')
  const [accountId, setAccountId] = useState('')
  const [displayName, setDisplayName] = useState('')
  const [candidateId, setCandidateId] = useState('')
  const [draftText, setDraftText] = useState('')
  const [edits, setEdits] = useState<Record<number, string>>({})
  const [checked, setChecked] = useState<number[]>([])
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const data = mentions.state.status === 'ready' ? mentions.state.value : null
  const candidates = discoveries.state.status === 'ready' ? discoveries.state.value.candidates : []

  async function saveProfile(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    if (!accountId.trim() || !displayName.trim()) { setError('填写公开账号 ID 和显示名称'); return }
    setBusy(true); setError(null)
    try {
      await new UpsertResearchMentionProfileMessage(platform, accountId.trim(), displayName.trim()).send()
      mentions.reload()
    } catch (problem) { setError(problem instanceof Error ? problem.message : '保存 @ 账号失败') }
    finally { setBusy(false) }
  }

  async function removeProfile(target: 'bilibili' | 'heybox'): Promise<void> {
    setBusy(true); setError(null)
    try { await new DeleteResearchMentionProfileMessage(target).send(); mentions.reload() }
    catch (problem) { setError(problem instanceof Error ? problem.message : '删除 @ 账号失败') }
    finally { setBusy(false) }
  }

  async function createDraft(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    const id = Number(candidateId)
    const candidate = candidates.find((value) => value.id === id)
    const profile = data?.profiles.find((value) => value.platform === candidate?.source.platform)
    if (!candidate || !profile) { setError('先选候选并配置对应平台的 @ 账号'); return }
    const text = draftText.trim() || `@${profile.displayName} 这条内容与你关注的主题有关：${candidate.source.title}`
    setBusy(true); setError(null)
    try {
      await new CreateResearchMentionDraftMessage(id, text).send()
      setCandidateId(''); setDraftText(''); mentions.reload()
    } catch (problem) { setError(problem instanceof Error ? problem.message : '创建 @ 草稿失败') }
    finally { setBusy(false) }
  }

  async function saveEdit(draft: ResearchMentionDraft): Promise<void> {
    const text = (edits[draft.id] ?? draft.text).trim()
    setBusy(true); setError(null)
    try { await new UpdateResearchMentionDraftMessage(draft.id, text).send(); mentions.reload() }
    catch (problem) { setError(problem instanceof Error ? problem.message : '编辑草稿失败') }
    finally { setBusy(false) }
  }

  async function approve(id: number): Promise<void> {
    if (!checked.includes(id)) return
    setBusy(true); setError(null)
    try {
      await new ApproveResearchMentionDraftMessage(id).send()
      setChecked((current) => current.filter((value) => value !== id)); mentions.reload()
    } catch (problem) { setError(problem instanceof Error ? problem.message : '确认草稿失败') }
    finally { setBusy(false) }
  }

  async function remove(id: number): Promise<void> {
    setBusy(true); setError(null)
    try { await new DeleteResearchMentionDraftMessage(id).send(); mentions.reload() }
    catch (problem) { setError(problem instanceof Error ? problem.message : '删除草稿失败') }
    finally { setBusy(false) }
  }

  return {
    mentions, discoveries, data, candidates, busy, error,
    form: { platform, accountId, displayName, candidateId, draftText, edits, checked },
    actions: { setPlatform, setAccountId, setDisplayName, setCandidateId, setDraftText,
      setEdits, setChecked, saveProfile, removeProfile, createDraft, saveEdit, approve, remove },
  }
}
