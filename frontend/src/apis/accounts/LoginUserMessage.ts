import { APIMessage } from '@/apis/shared/APIMessage'
import type { LoginUserResponse } from '@/apis/accounts/objects'

export class LoginUserMessage extends APIMessage<LoginUserResponse> {
  protected override get requiresAuthentication(): boolean {
    return false
  }

  constructor(
    readonly username: string,
    readonly password: string,
  ) {
    super()
  }
}
