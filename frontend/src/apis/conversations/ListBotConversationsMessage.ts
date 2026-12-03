import { APIMessage } from '@/apis/shared/APIMessage'
import type { ListBotConversationsResponse } from '@/apis/conversations/objects'

export class ListBotConversationsMessage extends APIMessage<ListBotConversationsResponse> {
  constructor(readonly botId: number) { super() }
}
