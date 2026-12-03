import { useParams } from 'react-router-dom'
import { parsePositiveInteger } from '@/shared/functions/parsePositiveInteger'

export function useBotRouteId(): number | null {
  return parsePositiveInteger(useParams().botId)
}
