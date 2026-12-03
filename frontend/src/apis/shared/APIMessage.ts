import { sendAPI } from '@/apis/shared/sendAPI'

export abstract class APIMessage<Response> {
  declare readonly responseType: Response

  protected get requiresAuthentication(): boolean {
    return true
  }

  send(): Promise<Response> {
    return sendAPI(this, this.requiresAuthentication)
  }
}
