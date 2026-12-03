import { APIMessage } from '@/apis/shared/APIMessage'
import type { ListConversationMessagesResponse } from '@/apis/conversations/objects'

export class ListConversationMessagesMessage extends APIMessage<ListConversationMessagesResponse> {
  constructor(readonly conversationId: number) {
    super()
  }
}
