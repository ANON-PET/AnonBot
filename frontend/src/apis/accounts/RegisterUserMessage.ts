import { APIMessage } from '@/apis/shared/APIMessage'
import type { RegisterUserResponse } from '@/apis/accounts/objects'

export class RegisterUserMessage extends APIMessage<RegisterUserResponse> {
  protected override get requiresAuthentication(): boolean {
    return false
  }

  constructor(
    readonly username: string,
    readonly displayName: string,
    readonly password: string,
  ) {
    super()
  }
}
