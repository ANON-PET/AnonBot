import { APIMessage } from '@/apis/shared/APIMessage'
import type { SummarizeSandboxMemoryResponse } from '@/apis/conversations/objects'

export class SummarizeSandboxMemoryMessage extends APIMessage<SummarizeSandboxMemoryResponse> {
  constructor(readonly botId: number) {
    super()
  }
}
