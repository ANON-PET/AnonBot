import { BotPreview } from '@/pages/createBot/components/BotPreview'
import { CreateBotForm } from '@/pages/createBot/components/CreateBotForm'
import { useCreateBotPage } from '@/pages/createBot/hooks/useCreateBotPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'

export default function CreateBotPage() {
  const page = useCreateBotPage()
  const { state, reload } = page.resource
  if (state.status === 'loading') return <LoadingState />
  if (state.status === 'error') return <ErrorState message={state.message} onRetry={reload} />

  return (
    <div className="grid gap-8">
      <PageHeader eyebrow="Create" title="给新成员一个名字" description="模板决定初始人设；名称和头像用于在控制台与群聊中识别它。" />
      <div className="grid gap-6 lg:grid-cols-[1fr_.72fr]">
        <CreateBotForm
          templates={state.value.templates}
          {...page.form}
          {...page.status}
          onTemplateChange={page.actions.setTemplateId}
          onNameChange={page.actions.setName}
          onAvatarUrlChange={page.actions.setAvatarUrl}
          onSubmit={page.actions.submit}
        />
        <BotPreview name={page.form.name} template={page.selectedTemplate} />
      </div>
    </div>
  )
}
