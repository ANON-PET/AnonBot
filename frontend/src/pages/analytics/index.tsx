import { StatisticExplanation } from '@/pages/analytics/components/StatisticExplanation'
import { StatisticMetrics } from '@/pages/analytics/components/StatisticMetrics'
import { useAnalyticsPage } from '@/pages/analytics/hooks/useAnalyticsPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'

export default function AnalyticsPage() {
  const page = useAnalyticsPage()
  const { state, reload } = page.resource
  if (state.status === 'loading') return <LoadingState label="正在聚合运行数据…" />
  if (state.status === 'error') return <ErrorState message={state.message} onRetry={reload} />

  return <div className="grid gap-8"><PageHeader eyebrow="Analytics" title="成员运行统计" description="统计由 conversations、chat_messages 和 bot_deployments 三个明确的数据来源聚合，不在前端猜测。" /><StatisticMetrics metrics={page.metrics} /><StatisticExplanation statistics={state.value} /></div>
}
