import { APIMessage } from '@/apis/shared/APIMessage'

export interface GetConnectionStatusResponse {
  primaryModel: 'deepseek' | 'ollama' | null
  deepSeekKeyConfigured: boolean
  assistantDeepSeekKeyConfigured: boolean
  chatKeyStored: boolean
  assistantKeyStored: boolean
  ollamaCondenserEnabled: boolean
  qzonePublisherConfigured: boolean
  snowLumaWebUiPortReachable: boolean
  snowLumaHttpPortReachable: boolean
  snowLumaLaunchConfigured: boolean
  snowLumaManagedProcessRunning: boolean
  snowLumaManagedProcessOwnedByCurrentUser: boolean
}

export class GetConnectionStatusMessage extends APIMessage<GetConnectionStatusResponse> {}
