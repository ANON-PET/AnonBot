import { APIMessage } from '@/apis/shared/APIMessage'

export interface SnowLumaProcessResponse { managedProcessRunning: boolean }
export class StartSnowLumaMessage extends APIMessage<SnowLumaProcessResponse> {}
