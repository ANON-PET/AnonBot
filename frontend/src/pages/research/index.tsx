import { ResearchForm } from '@/pages/research/components/ResearchForm'
import { ResearchList } from '@/pages/research/components/ResearchList'
import { PlatformSearchPanel } from '@/pages/research/components/PlatformSearchPanel'
import { ResearchWatchPanel } from '@/pages/research/components/ResearchWatchPanel'
import { ResearchMentionPanel } from '@/pages/research/components/ResearchMentionPanel'
import { useResearchPage } from '@/pages/research/hooks/useResearchPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'

export default function ResearchPage() {
  const page = useResearchPage()
  const { state, reload } = page.resource
  return <div className="grid gap-8"><PageHeader eyebrow="Research and review" title="资料侦察站" description="从 B站和小黑盒公开内容中初筛候选；公开 @ 评论须逐条核对确认。" /><PlatformSearchPanel onChoose={page.actions.chooseSource} /><ResearchWatchPanel onChoose={page.actions.chooseSource} /><ResearchMentionPanel /><div className="grid items-start gap-6 xl:grid-cols-[minmax(0,0.85fr)_minmax(0,1.15fr)]"><ResearchForm {...page.form} onSourceUrlChange={page.actions.setSourceUrl} onTitleChange={page.actions.setTitle} onSourceTextChange={page.actions.setSourceText} onInspect={page.actions.inspectSource} onSubmit={page.actions.submit} /><section>{state.status === 'loading' ? <LoadingState /> : state.status === 'error' ? <ErrorState message={state.message} onRetry={reload} /> : <ResearchList items={state.value.items} deletingId={page.deletingId} onDelete={page.actions.deleteItem} />}</section></div></div>
}
