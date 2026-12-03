import { PersonaChecklist } from '@/pages/personaStudio/components/PersonaChecklist'
import { PersonaForm } from '@/pages/personaStudio/components/PersonaForm'
import { usePersonaStudioPage } from '@/pages/personaStudio/hooks/usePersonaStudioPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'

export default function PersonaStudioPage() {
  const page = usePersonaStudioPage()
  const { state, reload } = page.resource
  if (state.status === 'loading') return <LoadingState />
  if (state.status === 'error') return <ErrorState message={state.message} onRetry={reload} />

  return (
    <div className="grid gap-8">
      <PageHeader eyebrow="Persona studio" title={`雕刻 ${state.value.bot.name} 的人设`} description="把含义不同的字段分开定义，避免用一段无法检查的长字符串代表整个角色。" />
      <div className="grid gap-6 xl:grid-cols-[1fr_22rem]">
        <PersonaForm
          persona={page.persona}
          saveState={page.saveState}
          generationBrief={page.generationBrief}
          generationState={page.generationState}
          onChange={page.update}
          onSubmit={page.save}
          onGenerationBriefChange={page.setGenerationBrief}
          onGenerateDraft={page.generateDraft}
        />
        <PersonaChecklist checks={page.checks} />
      </div>
    </div>
  )
}
