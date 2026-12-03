import type { MutationState } from '@/shared/types/MutationState'

interface FeedbackMessageProps {
  state: MutationState
}

export function FeedbackMessage({ state }: FeedbackMessageProps) {
  if (state.status === 'idle' || state.status === 'submitting') return null

  const colorClass = state.status === 'success'
    ? 'border-emerald-300/15 bg-emerald-300/[0.05] text-emerald-200'
    : 'border-rose-400/15 bg-rose-400/[0.06] text-rose-200'

  return (
    <p className={`rounded-xl border p-3 text-sm leading-5 ${colorClass}`} role="status">
      {state.message}
    </p>
  )
}
