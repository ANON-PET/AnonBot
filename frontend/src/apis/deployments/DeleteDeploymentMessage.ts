import { APIMessage } from '@/apis/shared/APIMessage'
import type { DeleteDeploymentResponse } from '@/apis/deployments/objects'

export class DeleteDeploymentMessage extends APIMessage<DeleteDeploymentResponse> {
  constructor(readonly deploymentId: number) {
    super()
  }
}
