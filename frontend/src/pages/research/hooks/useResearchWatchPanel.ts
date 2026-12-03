import { useState, type FormEvent } from 'react'
import { CreateResearchWatchMessage } from '@/apis/research/CreateResearchWatchMessage'
import { DeleteResearchWatchMessage } from '@/apis/research/DeleteResearchWatchMessage'
import { ListResearchWatchesMessage } from '@/apis/research/ListResearchWatchesMessage'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'

export function useResearchWatchPanel() {
  const resource = useAsyncResource(() => new ListResearchWatchesMessage().send(), [])
  const [platform, setPlatform] = useState<'bilibili' | 'heybox'>('bilibili')
  const [query, setQuery] = useState('')
  const [preference, setPreference] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)

  async function create(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    if (!query.trim() || busy) return
    setBusy(true)
    setError(null)
    try {
      await new CreateResearchWatchMessage(platform, query.trim(), preference.trim()).send()
      setQuery('')
      resource.reload()
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '创建每日关注失败')
    } finally {
      setBusy(false)
    }
  }

  async function remove(watchId: number): Promise<void> {
    if (busy) return
    if (!window.confirm('删除这条每日关注及其候选记录？')) return
    setBusy(true)
    setError(null)
    try {
      await new DeleteResearchWatchMessage(watchId).send()
      resource.reload()
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '删除每日关注失败')
    } finally {
      setBusy(false)
    }
  }

  return {
    resource,
    form: { platform, query, preference, busy, error },
    actions: { setPlatform, setQuery, setPreference, create, remove },
  }
}
