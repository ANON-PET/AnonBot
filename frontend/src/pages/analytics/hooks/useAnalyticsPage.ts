import { GetBotStatisticsMessage } from '@/apis/conversations/GetBotStatisticsMessage'
import { buildStatisticMetrics } from '@/pages/analytics/functions/buildStatisticMetrics'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'
import { useBotRouteId } from '@/shared/hooks/useBotRouteId'

export function useAnalyticsPage() {
  const botId = useBotRouteId()
  const resource = useAsyncResource(
    () => botId === null
      ? Promise.reject(new Error('地址中的 Bot ID 不是合法正整数'))
      : new GetBotStatisticsMessage(botId).send(),
    [botId],
  )
  const metrics = resource.state.status === 'ready'
    ? buildStatisticMetrics(resource.state.value)
    : []
  return { resource, metrics }
}
