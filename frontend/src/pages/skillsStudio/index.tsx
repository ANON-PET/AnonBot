import { AddSkillForm } from '@/pages/skillsStudio/components/AddSkillForm'
import { SkillsList } from '@/pages/skillsStudio/components/SkillsList'
import { useSkillsStudioPage } from '@/pages/skillsStudio/hooks/useSkillsStudioPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'

export default function SkillsStudioPage() {
  const page = useSkillsStudioPage()
  const { state, reload } = page.resource
  if (state.status === 'loading') return <LoadingState />
  if (state.status === 'error') return <ErrorState message={state.message} onRetry={reload} />

  return (
    <div className="grid gap-8">
      <PageHeader eyebrow="Skill rack" title={`${state.value.bot.name} 的技能架`} description="技能描述的是一项可启停的能力；人设决定它以什么角色和语气使用这些能力。" />
      <div className="grid gap-6 xl:grid-cols-[1fr_25rem]">
        <section className="grid content-start gap-4"><SkillsList skills={state.value.skills} changingSkillId={page.status.changingSkillId} onToggle={page.actions.toggle} /></section>
        <AddSkillForm {...page.form} submitting={page.status.submitting} error={page.status.error} onNameChange={page.actions.setName} onSkillTypeChange={page.actions.setSkillType} onInstructionsChange={page.actions.setInstructions} onSubmit={page.actions.add} />
      </div>
    </div>
  )
}
