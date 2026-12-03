import { GetBotDetailMessage } from '@/apis/bots/GetBotDetailMessage'
import { buildBotActions } from '@/pages/botDetail/functions/buildBotActions'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'
import { useBotRouteId } from '@/shared/hooks/useBotRouteId'

export function useBotDetailPage() {
  const botId = useBotRouteId()
  const resource = useAsyncResource(
    () => botId === null
      ? Promise.reject(new Error('地址中的 Bot ID 不是合法正整数'))
      : new GetBotDetailMessage(botId).send(),
    [botId],
  )
  const actions = resource.state.status === 'ready'
    ? buildBotActions(resource.state.value)
    : []
  return { resource, actions }
}
