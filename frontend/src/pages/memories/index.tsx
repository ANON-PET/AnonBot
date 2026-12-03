import { MemoryList } from '@/pages/memories/components/MemoryList'
import { useMemoriesPage } from '@/pages/memories/hooks/useMemoriesPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'

export default function MemoriesPage() {
  const page = useMemoriesPage()
  const { state, reload } = page.resource
  if (state.status === 'loading') return <LoadingState />
  if (state.status === 'error') return <ErrorState message={state.message} onRetry={reload} />

  return (
    <div className="grid gap-8">
      <PageHeader eyebrow="Memory" title="长期记忆" description="记忆会明确标记来源、作用范围和可见性；创建者可以随时查看和删除。" />
      <MemoryList memories={state.value.memories} deletingId={page.deletingId} deleteError={page.deleteError} onDelete={page.deleteMemory} />
    </div>
  )
}
