import { APIMessage } from '@/apis/shared/APIMessage'
import type { SnowLumaProcessResponse } from '@/apis/system/StartSnowLumaMessage'

export class StopSnowLumaMessage extends APIMessage<SnowLumaProcessResponse> {}
