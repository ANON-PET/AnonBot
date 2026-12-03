import { APIMessage } from '@/apis/shared/APIMessage'
import type { ClientRequestId, SendSandboxMessageResponse } from '@/apis/conversations/objects'

export class SendSandboxMessageMessage extends APIMessage<SendSandboxMessageResponse> {
  constructor(
    readonly botId: number,
    readonly clientRequestId: ClientRequestId,
    readonly content: string,
  ) {
    super()
  }
}
