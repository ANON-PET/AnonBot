import type { APIMessage } from '@/apis/shared/APIMessage'

export function apiNameOf(message: APIMessage<unknown>): string {
  return message.constructor.name.replace(/Message$/, '').toLowerCase()
}
