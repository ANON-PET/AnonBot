import { TemplateGrid } from '@/pages/templates/components/TemplateGrid'
import { useTemplatesPage } from '@/pages/templates/hooks/useTemplatesPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'

export default function TemplatesPage() {
  const { state, reload } = useTemplatesPage()
  if (state.status === 'loading') return <LoadingState label="正在整理模板图鉴…" />
  if (state.status === 'error') return <ErrorState message={state.message} onRetry={reload} />

  return <div className="grid gap-8"><PageHeader eyebrow="Template library" title="先选一个角色原型" description="模板只提供起点。创建后，你仍可以完整改写背景、性格、说话方式、群内职责和系统提示词。" /><TemplateGrid templates={state.value.templates} /></div>
}
