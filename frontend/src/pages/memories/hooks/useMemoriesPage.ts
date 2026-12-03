import { useState } from 'react'
import { DeleteBotMemoryMessage } from '@/apis/conversations/DeleteBotMemoryMessage'
import { ListBotMemoriesMessage } from '@/apis/conversations/ListBotMemoriesMessage'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'
import { useBotRouteId } from '@/shared/hooks/useBotRouteId'

export function useMemoriesPage() {
  const botId = useBotRouteId()
  const resource = useAsyncResource(
    () => botId === null
      ? Promise.reject(new Error('地址中的 Bot ID 不是合法正整数'))
      : new ListBotMemoriesMessage(botId).send(),
    [botId],
  )
  const [deletingId, setDeletingId] = useState<number | null>(null)
  const [deleteError, setDeleteError] = useState<string | null>(null)

  async function deleteMemory(memoryId: number): Promise<void> {
    if (botId === null) return
    setDeletingId(memoryId)
    setDeleteError(null)
    try {
      await new DeleteBotMemoryMessage(botId, memoryId).send()
      resource.reload()
    } catch (problem) {
      setDeleteError(problem instanceof Error ? problem.message : '删除记忆失败')
    } finally {
      setDeletingId(null)
    }
  }

  return { resource, deletingId, deleteError, deleteMemory }
}
