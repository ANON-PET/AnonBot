import { ExternalLink, RefreshCw } from 'lucide-react'
import { useState } from 'react'
import type { BotDeployment } from '@/apis/deployments/objects'
import { GetConnectionStatusMessage } from '@/apis/system/GetConnectionStatusMessage'
import { StartSnowLumaMessage } from '@/apis/system/StartSnowLumaMessage'
import { StopSnowLumaMessage } from '@/apis/system/StopSnowLumaMessage'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'
import type { MutationState } from '@/shared/types/MutationState'

export function SnowLumaRuntimePanel({ deployments, configState }: { deployments: BotDeployment[]; configState: MutationState }) {
  const runtime = useAsyncResource(() => new GetConnectionStatusMessage().send(), [])
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const status = runtime.state.status === 'ready' ? runtime.state.value : null
  const hasOneBotDeployment = deployments.some((item) => item.platform === 'onebot_v11')
  const oneBotConnected = deployments.some((item) => item.platform === 'onebot_v11' && item.status === 'running')

  async function changeRunning(start: boolean): Promise<void> {
    setBusy(true); setError(null)
    try {
      if (start) await new StartSnowLumaMessage().send()
      else await new StopSnowLumaMessage().send()
      runtime.reload()
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : 'SnowLuma 进程操作失败')
    } finally { setBusy(false) }
  }

  return <Card className="grid gap-4 p-5">
    <div className="flex flex-wrap items-center justify-between gap-3">
      <h2 className="font-semibold text-white">SnowLuma 接入步骤</h2>
      <div className="flex flex-wrap gap-2">
        <Button type="button" variant="secondary" disabled={busy || configState.status === 'error' || configState.status === 'submitting' || !hasOneBotDeployment || !status?.snowLumaLaunchConfigured || status.snowLumaManagedProcessRunning || status.snowLumaWebUiPortReachable} onClick={() => void changeRunning(true)}>启动 SnowLuma</Button>
        <Button type="button" variant="secondary" disabled={busy || !status?.snowLumaManagedProcessOwnedByCurrentUser} onClick={() => void changeRunning(false)}>停止我启动的进程</Button>
        <Button type="button" variant="secondary" onClick={runtime.reload}><RefreshCw className="size-4" />刷新状态</Button>
      </div>
    </div>
    <div className="grid gap-3 text-sm sm:grid-cols-3">
      <p>WebUI 端口 5099：{status ? status.snowLumaWebUiPortReachable ? '有本机服务监听' : '未检测到监听' : '待检测'}</p>
      <p>HTTP 动作端口 3000：{status ? status.snowLumaHttpPortReachable ? '有本机服务监听' : '未检测到监听' : '待检测'}</p>
      <p>OneBot 连接：{oneBotConnected ? '已认证连接' : '尚未连接'}</p>
    </div>
    <p className="text-xs text-slate-400">进程管理：{status?.snowLumaManagedProcessRunning ? '由平台启动，正在运行' : status?.snowLumaWebUiPortReachable ? '已有外部服务；平台不会接管或停止它' : status?.snowLumaLaunchConfigured ? '可从已配置目录启动' : '未配置安装目录'}</p>
    {runtime.state.status === 'error' ? <p role="alert" className="text-sm text-rose-200">本机状态读取失败：{runtime.state.message}</p> : null}
    {error ? <p role="alert" className="text-sm text-rose-200">{error}</p> : null}
    <p className="text-sm leading-6 text-slate-300">{configState.status === 'error'
      ? '配置尚未写入；请先在上方重试，成功后再启动 SnowLuma。'
      : !status?.snowLumaWebUiPortReachable
      ? !hasOneBotDeployment ? '先在本页为 Bot 创建 SnowLuma 部署。' : status?.snowLumaLaunchConfigured ? '确认 OneBot 配置已写入，再启动 SnowLuma 并刷新状态。' : '先在启动脚本中配置 SnowLuma 解压目录，再重启后端。'
      : !oneBotConnected
        ? '打开 SnowLuma WebUI，由你确认 QQ 已登录并完成 hook；如果配置自动写入成功，无需再次粘贴连接令牌。'
        : 'OneBot 已连接。请用另一个测试 QQ 发送私聊，确认收到回复。'}</p>
    <a href="http://127.0.0.1:5099" target="_blank" rel="noreferrer" className="inline-flex w-fit items-center gap-2 text-sm text-cyan-200">打开本机 SnowLuma WebUI<ExternalLink className="size-4" /></a>
    <p className="text-xs leading-5 text-slate-500">端口有监听不等于确认是 SnowLuma，也不能证明 QQ 已 hook。平台只能停止本次后端自己启动的进程；WebUI 密码和 QQ 登录由你在 SnowLuma 本机管理。</p>
  </Card>
}
