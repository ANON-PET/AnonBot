import { StatusBadge } from '@/components/ui/StatusBadge'
import { BotActionGrid } from '@/pages/botDetail/components/BotActionGrid'
import { BotProfileCard } from '@/pages/botDetail/components/BotProfileCard'
import { useBotDetailPage } from '@/pages/botDetail/hooks/useBotDetailPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'

export default function BotDetailPage() {
  const page = useBotDetailPage()
  const { state, reload } = page.resource
  if (state.status === 'loading') return <LoadingState />
  if (state.status === 'error') return <ErrorState message={state.message} onRetry={reload} />

  const { bot } = state.value
  return (
    <div className="grid gap-8">
      <PageHeader eyebrow="Digital member" title={bot.name} description={bot.persona.groupRole || '这个成员还没有定义群内职责。'} actions={<StatusBadge value={bot.status} />} />
      <section className="grid gap-5 xl:grid-cols-[.8fr_1.2fr]">
        <BotProfileCard bot={bot} />
        <BotActionGrid actions={page.actions} />
      </section>
    </div>
  )
}
