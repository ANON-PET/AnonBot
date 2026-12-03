import { APIMessage } from '@/apis/shared/APIMessage'
import type { ListBotTemplatesResponse } from '@/apis/templates/objects'

export class ListBotTemplatesMessage extends APIMessage<ListBotTemplatesResponse> {
  protected override get requiresAuthentication(): boolean {
    return false
  }
}
