import { APIMessage } from '@/apis/shared/APIMessage'
import type { ModelKeyPurpose } from '@/apis/system/SaveModelKeyMessage'

export interface TestModelKeyResponse {
  purpose: ModelKeyPurpose
  available: boolean
  detail: string
}

export class TestModelKeyMessage extends APIMessage<TestModelKeyResponse> {
  constructor(readonly purpose: ModelKeyPurpose) {
    super()
  }
}
