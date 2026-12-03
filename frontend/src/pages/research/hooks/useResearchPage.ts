import { useState, type FormEvent } from 'react'
import { CreateResearchDigestMessage } from '@/apis/research/CreateResearchDigestMessage'
import { DeleteResearchItemMessage } from '@/apis/research/DeleteResearchItemMessage'
import { ListResearchItemsMessage } from '@/apis/research/ListResearchItemsMessage'
import { InspectResearchSourceMessage } from '@/apis/research/InspectResearchSourceMessage'
import type { DiscoveredResearchSource } from '@/apis/research/objects'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'

export function useResearchPage() {
  const resource = useAsyncResource(() => new ListResearchItemsMessage().send(), [])
  const [sourceUrl, setSourceUrl] = useState('')
  const [title, setTitle] = useState('')
  const [sourceText, setSourceText] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [inspecting, setInspecting] = useState(false)
  const [deletingId, setDeletingId] = useState<number | null>(null)
  const [error, setError] = useState<string | null>(null)

  async function submit(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    setSubmitting(true)
    setError(null)
    try {
      await new CreateResearchDigestMessage(sourceUrl, title, sourceText).send()
      setSourceUrl('')
      setTitle('')
      setSourceText('')
      resource.reload()
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '资料整理失败')
    } finally {
      setSubmitting(false)
    }
  }

  async function inspectSource(): Promise<void> {
    if (!sourceUrl.trim()) return
    setInspecting(true)
    setError(null)
    try {
      const response = await new InspectResearchSourceMessage(sourceUrl.trim()).send()
      setSourceUrl(response.source.sourceUrl)
      setTitle(response.source.title)
      const visibleMetadata = [
        response.source.author ? `作者 / UP主：${response.source.author}` : null,
        response.source.description,
      ].filter((value): value is string => value !== null)
      if (visibleMetadata.length > 0) setSourceText(visibleMetadata.join('\n\n'))
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '公开页面信息读取失败')
    } finally {
      setInspecting(false)
    }
  }

  async function deleteItem(itemId: number): Promise<void> {
    setDeletingId(itemId)
    setError(null)
    try {
      await new DeleteResearchItemMessage(itemId).send()
      resource.reload()
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '删除资料失败')
    } finally {
      setDeletingId(null)
    }
  }

  function chooseSource(candidate: DiscoveredResearchSource): void {
    setSourceUrl(candidate.source.sourceUrl)
    setTitle(candidate.source.title)
    setSourceText(candidate.source.description ?? '')
    setError(null)
  }

  return {
    resource,
    form: { sourceUrl, title, sourceText, submitting, inspecting, error },
    deletingId,
    actions: { setSourceUrl, setTitle, setSourceText, inspectSource, submit, deleteItem, chooseSource },
  }
}
