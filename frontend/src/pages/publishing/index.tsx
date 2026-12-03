import { QzoneDraftForm } from '@/pages/publishing/components/QzoneDraftForm'
import { QzoneDraftList } from '@/pages/publishing/components/QzoneDraftList'
import { QzoneCommentPanel } from '@/pages/publishing/components/QzoneCommentPanel'
import { QzoneDraftGenerator } from '@/pages/publishing/components/QzoneDraftGenerator'
import { usePublishingPage } from '@/pages/publishing/hooks/usePublishingPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'
import { Button } from '@/components/ui/Button'

export default function PublishingPage() {
  const page = usePublishingPage()
  const { state, reload } = page.resource
  return <div className="grid gap-8">
    <PageHeader eyebrow="Review before publish" title="QQ 空间发布台" description="给 Bot 一个主题，让它按人设生成说说；你可以修改，再逐条确认定时发布。" actions={<Button variant="secondary" onClick={reload}>刷新状态</Button>} />
    {page.error ? <p role="alert" className="rounded-xl border border-rose-400/20 p-4 text-sm text-rose-200">{page.error}</p> : null}
    {state.status === 'ready' ? <p className="rounded-xl border border-white/10 bg-slate-950/35 p-4 text-sm text-slate-300">{state.value.connectorConfigured ? '本机发布地址与目标 QQ 已配置；是否在线仍需在 Windows 实测。' : '本机发布通道未配置：草稿可保存和审核，但不会自动发到 QQ 空间。'}</p> : null}
    <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,0.85fr)_minmax(0,1.15fr)]">
      <section className="grid gap-6">
        {page.bots.state.status === 'error' ? <p role="alert" className="text-sm text-rose-200">读取 Bot 列表失败：{page.bots.state.message}</p> : null}
        <QzoneDraftGenerator
          bots={page.bots.state.status === 'ready' ? page.bots.state.value.bots : []}
          selectedBotId={page.generator.selectedBotId}
          brief={page.generator.brief}
          state={page.generator.state}
          onBotChange={page.actions.setChosenBotId}
          onBriefChange={page.actions.setBrief}
          onGenerate={() => { void page.actions.generate() }}
        />
        <QzoneDraftForm {...page.form} onContentChange={page.actions.setContent} onVisibilityChange={page.actions.setVisibility} onScheduledAtChange={page.actions.setScheduledAt} onSubmit={page.actions.create} />
      </section>
      <section>{state.status === 'loading' ? <LoadingState /> : state.status === 'error' ? <ErrorState message={state.message} onRetry={reload} /> : <QzoneDraftList posts={state.value.posts} busyId={page.busyId} onApprove={page.actions.approve} onDelete={page.actions.remove} />}</section>
    </div>
    <QzoneCommentPanel />
  </div>
}
