import { APIMessage } from '@/apis/shared/APIMessage'
import type { QzoneAccountResponse } from '@/apis/publishing/objects'
export class AddQzoneAllowedAccountMessage extends APIMessage<QzoneAccountResponse> {
  constructor(readonly targetUin: number) { super() }
}
