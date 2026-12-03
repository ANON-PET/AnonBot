import { APIMessage } from '@/apis/shared/APIMessage'
import type { ApplySnowLumaConfigResponse } from '@/apis/deployments/objects'

export class ApplySnowLumaConfigMessage extends APIMessage<ApplySnowLumaConfigResponse> {
  constructor(
    readonly deploymentId: number,
    readonly accessToken: string,
  ) {
    super()
  }
}
