import { APIMessage } from '@/apis/shared/APIMessage'
import type { RegenerateOneBotSetupResponse } from '@/apis/deployments/objects'

export class RegenerateOneBotSetupMessage extends APIMessage<RegenerateOneBotSetupResponse> {
  constructor(readonly deploymentId: number) {
    super()
  }
}
