import { APIMessage } from '@/apis/shared/APIMessage'

export type ModelKeyPurpose = 'chat' | 'assistant'
export interface SaveModelKeyResponse { purpose: ModelKeyPurpose; configured: boolean }

export class SaveModelKeyMessage extends APIMessage<SaveModelKeyResponse> {
  constructor(readonly purpose: ModelKeyPurpose, readonly apiKey: string) {
    super()
  }
}
