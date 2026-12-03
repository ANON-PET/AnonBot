import { CreateDeploymentForm } from '@/pages/deployment/components/CreateDeploymentForm'
import { DeploymentList } from '@/pages/deployment/components/DeploymentList'
import { SnowLumaSetupPanel } from '@/pages/deployment/components/SnowLumaSetupPanel'
import { SnowLumaRuntimePanel } from '@/pages/deployment/components/SnowLumaRuntimePanel'
import { useDeploymentPage } from '@/pages/deployment/hooks/useDeploymentPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState, LoadingState } from '@/shared/components/PageState'

export default function DeploymentPage() {
  const page = useDeploymentPage()
  const { state, reload } = page.resource
  const setup = page.oneBotSetup
  if (state.status === 'loading') return <LoadingState />
  if (state.status === 'error') return <ErrorState message={state.message} onRetry={reload} />

  return (
    <div className="grid gap-8">
      <PageHeader eyebrow="Deployment" title={`部署 ${state.value.bot.name}`} description="第一版通过 SnowLuma / OneBot v11 接收 QQ 私聊；群聊能力保留但默认关闭。" />
      {setup ? (
        <SnowLumaSetupPanel
          setup={setup}
          configState={page.configState}
          onRetry={() => { void page.actions.applySnowLumaConfig(setup) }}
        />
      ) : null}
      <SnowLumaRuntimePanel deployments={state.value.deployments} configState={page.configState} />
      <div className="grid gap-6 xl:grid-cols-[1fr_25rem]">
        <section className="grid content-start gap-4">
          <DeploymentList
            deployments={state.value.deployments}
            operation={page.operation}
            onRegenerateSetup={page.actions.regenerateOneBotSetup}
            onDelete={page.actions.deleteDeployment}
          />
        </section>
        <CreateDeploymentForm
          botStatus={state.value.bot.status}
          {...page.form}
          createState={page.createState}
          onPlatformChange={page.actions.changePlatform}
          onExternalBotIdChange={page.actions.changeExternalBotId}
          onAuthorizedRequesterIdChange={page.actions.changeAuthorizedRequesterId}
          onSubmit={page.actions.create}
        />
      </div>
    </div>
  )
}
