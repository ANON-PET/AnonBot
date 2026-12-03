import { ListMyBotsMessage } from '@/apis/bots/ListMyBotsMessage'
import { DeleteBotMessage } from '@/apis/bots/DeleteBotMessage'
import { GetBotDetailMessage } from '@/apis/bots/GetBotDetailMessage'
import { useState } from 'react'
import { useCurrentUser } from '@/stores/sessionStore'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'
import { buildDashboardMetrics } from '@/pages/dashboard/functions/buildDashboardMetrics'

export function useDashboardPage() {
  const user = useCurrentUser()
  const resource = useAsyncResource(() => new ListMyBotsMessage().send(), [])
  const metrics = resource.state.status === 'ready'
    ? buildDashboardMetrics(resource.state.value.bots)
    : []
  const [chosenBotId, setChosenBotId] = useState<number | null>(null)
  const bots = resource.state.status === 'ready' ? resource.state.value.bots : []
  const selectedBotId = chosenBotId !== null && bots.some((bot) => bot.id === chosenBotId)
    ? chosenBotId
    : bots[0]?.id ?? null
  const journey = useAsyncResource(
    () => selectedBotId === null
      ? Promise.resolve(null)
      : new GetBotDetailMessage(selectedBotId).send(),
    [selectedBotId],
  )

  const [pendingDeleteBotId, setPendingDeleteBotId] = useState<number | null>(null)
  const [deletingBotId, setDeletingBotId] = useState<number | null>(null)
  const [deleteError, setDeleteError] = useState<string | null>(null)

  async function deleteBot(botId: number): Promise<void> {
    setDeletingBotId(botId)
    setDeleteError(null)
    try {
      await new DeleteBotMessage(botId).send()
      setPendingDeleteBotId(null)
      resource.reload()
    } catch (problem) {
      setDeleteError(problem instanceof Error ? problem.message : '删除失败')
    } finally {
      setDeletingBotId(null)
    }
  }

  return {
    user,
    resource,
    metrics,
    selectedBotId,
    chooseBot: setChosenBotId,
    journey,
    pendingDeleteBotId,
    deletingBotId,
    deleteError,
    requestDelete: setPendingDeleteBotId,
    cancelDelete: () => setPendingDeleteBotId(null),
    deleteBot,
  }
}
