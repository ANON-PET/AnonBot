import { useState, type FormEvent } from 'react'
import { GetBotDetailMessage } from '@/apis/bots/GetBotDetailMessage'
import { CreateDeploymentMessage } from '@/apis/deployments/CreateDeploymentMessage'
import { ApplySnowLumaConfigMessage } from '@/apis/deployments/ApplySnowLumaConfigMessage'
import { DeleteDeploymentMessage } from '@/apis/deployments/DeleteDeploymentMessage'
import { RegenerateOneBotSetupMessage } from '@/apis/deployments/RegenerateOneBotSetupMessage'
import type { ChatPlatform, OneBotDeploymentSetup } from '@/apis/deployments/objects'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'
import { useBotRouteId } from '@/shared/hooks/useBotRouteId'
import type { MutationState } from '@/shared/types/MutationState'

export function useDeploymentPage() {
  const botId = useBotRouteId()
  const resource = useAsyncResource(
    () => botId === null
      ? Promise.reject(new Error('地址中的 Bot ID 不是合法正整数'))
      : new GetBotDetailMessage(botId).send(),
    [botId],
  )
  const [platform, setPlatform] = useState<ChatPlatform>('onebot_v11')
  const [externalBotId, setExternalBotId] = useState('')
  const [authorizedRequesterId, setAuthorizedRequesterId] = useState('')
  const [oneBotSetup, setOneBotSetup] = useState<OneBotDeploymentSetup | null>(null)
  const [configState, setConfigState] = useState<MutationState>({ status: 'idle' })
  const [createState, setCreateState] = useState<MutationState>({ status: 'idle' })
  const [operation, setOperation] = useState<{
    deploymentId: number
    state: MutationState
  } | null>(null)

  function changePlatform(value: ChatPlatform): void {
    setPlatform(value)
    setOneBotSetup(null)
    setConfigState({ status: 'idle' })
    setCreateState({ status: 'idle' })
  }

  async function applySnowLumaConfig(setup: OneBotDeploymentSetup): Promise<MutationState> {
    setConfigState({ status: 'submitting' })
    try {
      await new ApplySnowLumaConfigMessage(setup.deploymentId, setup.accessToken).send()
      const result: MutationState = {
        status: 'success',
        message: '已写入 SnowLuma 2.4.0 的账号配置；启动 SnowLuma 后连接才会生效。',
      }
      setConfigState(result)
      return result
    } catch (problem) {
      const result: MutationState = {
        status: 'error',
        message: problem instanceof Error ? problem.message : '自动写入 SnowLuma 配置失败',
      }
      setConfigState(result)
      return result
    }
  }

  function changeExternalBotId(value: string): void {
    setExternalBotId(value)
    setCreateState({ status: 'idle' })
  }

  function changeAuthorizedRequesterId(value: string): void {
    setAuthorizedRequesterId(value)
    setCreateState({ status: 'idle' })
  }

  async function create(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    if (botId === null) {
      setCreateState({ status: 'error', message: '地址中的 Bot ID 不是合法正整数' })
      return
    }
    const requesterId = Number(authorizedRequesterId.trim())
    if (platform === 'onebot_v11' && (!Number.isSafeInteger(requesterId) || requesterId <= 0)) {
      setCreateState({ status: 'error', message: '授权操作 QQ 必须是正整数' })
      return
    }
    setCreateState({ status: 'submitting' })
    try {
      const response = await new CreateDeploymentMessage(
        botId,
        platform,
        platform === 'web_sandbox' ? null : externalBotId.trim(),
        platform === 'onebot_v11' ? requesterId : null,
      ).send()
      setOneBotSetup(response.oneBotSetup)
      const applied = response.oneBotSetup
        ? await applySnowLumaConfig(response.oneBotSetup)
        : null
      setCreateState({
        status: 'success',
        message: response.oneBotSetup
          ? applied?.status === 'success'
            ? '部署已创建，SnowLuma 配置已自动写入。'
            : '部署已创建，但尚未写入 SnowLuma 配置。请查看下方提示并重试。'
          : '部署记录已创建为 Pending。外部连接尚未启动。',
      })
      resource.reload()
    } catch (problem) {
      setCreateState({
        status: 'error',
        message: problem instanceof Error ? problem.message : '创建失败',
      })
    }
  }

  async function regenerateOneBotSetup(deploymentId: number): Promise<void> {
    setOperation({ deploymentId, state: { status: 'submitting' } })
    try {
      const response = await new RegenerateOneBotSetupMessage(deploymentId).send()
      setOneBotSetup(response.oneBotSetup)
      const applied = await applySnowLumaConfig(response.oneBotSetup)
      setOperation({
        deploymentId,
        state: {
          status: 'success',
          message: applied.status === 'success'
            ? '旧连接令牌已失效，新配置已写入 SnowLuma。'
            : '旧连接令牌已失效，但新配置尚未写入 SnowLuma；请在下方重试。',
        },
      })
      resource.reload()
    } catch (problem) {
      setOperation({
        deploymentId,
        state: {
          status: 'error',
          message: problem instanceof Error ? problem.message : '重新生成配置失败',
        },
      })
    }
  }

  async function deleteDeployment(deploymentId: number): Promise<void> {
    if (!window.confirm('确定删除这个部署吗？对应连接会立即失效。')) return
    setOperation({ deploymentId, state: { status: 'submitting' } })
    try {
      await new DeleteDeploymentMessage(deploymentId).send()
      if (oneBotSetup?.deploymentId === deploymentId) setOneBotSetup(null)
      setOperation(null)
      resource.reload()
    } catch (problem) {
      setOperation({
        deploymentId,
        state: {
          status: 'error',
          message: problem instanceof Error ? problem.message : '删除部署失败',
        },
      })
    }
  }

  return {
    resource,
    form: { platform, externalBotId, authorizedRequesterId },
    oneBotSetup,
    configState,
    createState,
    operation,
    actions: {
      changePlatform,
      changeExternalBotId,
      changeAuthorizedRequesterId,
      create,
      regenerateOneBotSetup,
      deleteDeployment,
      applySnowLumaConfig,
    },
  }
}
