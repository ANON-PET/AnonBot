import { APIMessage } from '@/apis/shared/APIMessage'
import type { CreateQzonePostResponse, QzoneVisibility } from '@/apis/publishing/objects'

export class CreateQzonePostMessage extends APIMessage<CreateQzonePostResponse> {
  constructor(
    readonly content: string,
    readonly visibility: QzoneVisibility,
    readonly scheduledAt: string,
  ) {
    super()
  }
}
