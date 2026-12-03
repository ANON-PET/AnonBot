import { APIMessage } from '@/apis/shared/APIMessage'
import type { ChatPlatform, CreateDeploymentResponse } from '@/apis/deployments/objects'

export class CreateDeploymentMessage extends APIMessage<CreateDeploymentResponse> {
  constructor(
    readonly botId: number,
    readonly platform: ChatPlatform,
    readonly externalBotId: string | null,
    readonly authorizedRequesterId: number | null,
  ) {
    super()
  }
}
