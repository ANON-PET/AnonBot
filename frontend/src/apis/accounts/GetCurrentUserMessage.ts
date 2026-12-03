import { APIMessage } from '@/apis/shared/APIMessage'
import type { GetCurrentUserResponse } from '@/apis/accounts/objects'

export class GetCurrentUserMessage extends APIMessage<GetCurrentUserResponse> {}
