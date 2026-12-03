import type { ChatMessage } from '@/apis/conversations/objects'

export function mergeMessages(
  current: ChatMessage[],
  incoming: Array<ChatMessage | null>,
): ChatMessage[] {
  const byId = new Map(current.map((message) => [message.id, message]))
  incoming.forEach((message) => {
    if (message) byId.set(message.id, message)
  })
  return [...byId.values()].sort((left, right) => left.id - right.id)
}
