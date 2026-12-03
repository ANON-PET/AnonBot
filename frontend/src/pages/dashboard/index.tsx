import { Boxes, Plus } from 'lucide-react'
import { Link } from 'react-router-dom'
import { BotGallery } from '@/pages/dashboard/components/BotGallery'
import { BuildJourney } from '@/pages/dashboard/components/BuildJourney'
import { DashboardMetrics } from '@/pages/dashboard/components/DashboardMetrics'
import { useDashboardPage } from '@/pages/dashboard/hooks/useDashboardPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'

export default function DashboardPage() {
  const page = useDashboardPage()
  const { state, reload } = page.resource
  if (state.status === 'loading') return <LoadingState />
  if (state.status === 'error') return <ErrorState message={state.message} onRetry={reload} />

  return (
    <div className="grid gap-8">
      <PageHeader
        eyebrow="Creator dashboard"
        title={`晚上好，${page.user?.displayName ?? '创建者'}`}
        description="从一个清楚的人设开始，把能力、部署与对话数据组织成可解释的数字成员。"
        actions={<><Link to="/templates" className="inline-flex min-h-10 items-center gap-2 rounded-xl border border-white/10 bg-white/[0.05] px-4 py-2 text-sm font-semibold text-white transition hover:bg-white/[0.1]"><Boxes className="size-4" />浏览模板</Link><Link to="/bots/new" className="inline-flex min-h-10 items-center gap-2 rounded-xl bg-indigo-500 px-4 py-2 text-sm font-semibold text-white transition hover:bg-indigo-400"><Plus className="size-4" />创建成员</Link></>}
      />
      <BuildJourney bots={state.value.bots} selectedBotId={page.selectedBotId} onChooseBot={page.chooseBot} journey={page.journey.state} />
      <DashboardMetrics metrics={page.metrics} />
      <BotGallery
        bots={state.value.bots}
        pendingDeleteBotId={page.pendingDeleteBotId}
        deletingBotId={page.deletingBotId}
        deleteError={page.deleteError}
        onRequestDelete={page.requestDelete}
        onCancelDelete={page.cancelDelete}
        onDelete={page.deleteBot}
      />
    </div>
  )
}
