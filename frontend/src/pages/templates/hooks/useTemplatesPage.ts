import { ListBotTemplatesMessage } from '@/apis/templates/ListBotTemplatesMessage'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'

export function useTemplatesPage() {
  return useAsyncResource(() => new ListBotTemplatesMessage().send(), [])
}
