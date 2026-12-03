import { APIMessage } from '@/apis/shared/APIMessage'
import type { QzoneAccountResponse } from '@/apis/publishing/objects'
export class RemoveQzoneAllowedAccountMessage extends APIMessage<QzoneAccountResponse> {
  constructor(readonly targetUin: number) { super() }
}
