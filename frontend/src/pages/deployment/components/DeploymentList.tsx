import { Cable, Globe2, RefreshCw, Trash2 } from 'lucide-react'
import type { BotDeployment } from '@/apis/deployments/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { FeedbackMessage } from '@/components/ui/FeedbackMessage'
import { StatusBadge } from '@/components/ui/StatusBadge'
import { platformNames } from '@/pages/deployment/constants/platformNames'
import { diagnoseDeployment } from '@/pages/deployment/functions/diagnoseDeployment'
import { formatDate } from '@/shared/functions/formatDate'
import type { MutationState } from '@/shared/types/MutationState'

interface DeploymentListProps {
  deployments: BotDeployment[]
  operation: { deploymentId: number; state: MutationState } | null
  onRegenerateSetup: (deploymentId: number) => void
  onDelete: (deploymentId: number) => void
}

export function DeploymentList(props: DeploymentListProps) {
  if (props.deployments.length === 0) {
    return (
      <Card className="grid min-h-56 place-items-center p-7 text-center">
        <div>
          <Cable className="mx-auto text-slate-600" />
          <h2 className="mt-4 font-semibold text-white">还没有部署配置</h2>
          <p className="mt-2 text-sm text-slate-500">从右侧选择一个平台。</p>
        </div>
      </Card>
    )
  }

  return props.deployments.map((deployment) => {
    const operationState = props.operation?.deploymentId === deployment.id
      ? props.operation.state
      : { status: 'idle' as const }
    const submitting = operationState.status === 'submitting'
    const diagnosis = deployment.platform === 'onebot_v11' ? diagnoseDeployment(deployment) : null

    return (
      <Card key={deployment.id} className="grid gap-4 p-5">
        <div className="flex items-start justify-between gap-4">
          <div className="flex items-center gap-4">
            <span className="grid size-11 place-items-center rounded-xl bg-sky-400/10 text-sky-200">
              <Globe2 className="size-5" />
            </span>
            <div>
              <h2 className="font-semibold text-white">{platformNames[deployment.platform]}</h2>
              <p className="mt-1 text-xs text-slate-600">创建于 {formatDate(deployment.createdAt)}</p>
            </div>
          </div>
          <StatusBadge value={deployment.status} />
        </div>
        {deployment.externalBotId ? (
          <p className="rounded-xl bg-black/15 p-3 text-xs text-slate-500">
            External Bot ID · {deployment.externalBotId}
          </p>
        ) : null}
        {deployment.platform === 'onebot_v11' ? (
          <div className="grid gap-2 rounded-xl border border-white/[0.06] bg-black/10 p-3 text-xs text-slate-500 sm:grid-cols-2">
            <p>授权操作 QQ：{deployment.authorizedRequesterId ?? '未绑定（旧部署）'}</p>
            <p>已连接 {deployment.connectionAttempts} 次</p>
            <p>最近连接：{deployment.lastConnectedAt ? formatDate(deployment.lastConnectedAt) : '尚未连接'}</p>
            <p>最近事件：{deployment.lastEventAt ? formatDate(deployment.lastEventAt) : '尚未收到事件'}</p>
            <p>最近断开：{deployment.lastDisconnectedAt ? formatDate(deployment.lastDisconnectedAt) : '—'}</p>
          </div>
        ) : null}
        {deployment.status === 'pending' && deployment.platform === 'onebot_v11' ? (
          <p className="text-xs leading-5 text-amber-100/80">
            等待 SnowLuma 使用本次配置连接；pending 不表示 QQ 已在线。
          </p>
        ) : null}
        {deployment.lastError ? (
          <p className="rounded-xl border border-rose-300/15 bg-rose-400/[0.06] p-3 text-xs text-rose-100">
            最近错误：{deployment.lastError}
          </p>
        ) : null}
        {diagnosis ? <div className="rounded-xl border border-cyan-300/15 bg-cyan-300/[0.04] p-4 text-sm text-slate-300"><p className="font-semibold text-cyan-100">{diagnosis.title}</p><ol className="mt-2 list-decimal space-y-1 pl-5 leading-6">{diagnosis.nextSteps.map((step) => <li key={step}>{step}</li>)}</ol></div> : null}
        <FeedbackMessage state={operationState} />
        <div className="flex flex-wrap justify-end gap-2">
          {deployment.platform === 'onebot_v11' ? (
            <Button
              type="button"
              variant="secondary"
              disabled={submitting}
              onClick={() => props.onRegenerateSetup(deployment.id)}
            >
              <RefreshCw className="size-4" />
              重新生成连接配置
            </Button>
          ) : null}
          <Button
            type="button"
            variant="danger"
            disabled={submitting}
            onClick={() => props.onDelete(deployment.id)}
          >
            <Trash2 className="size-4" />
            删除部署
          </Button>
        </div>
      </Card>
    )
  })
}
