import { CheckCircle2, ShieldCheck } from 'lucide-react'
import type { FormEvent } from 'react'
import type { BotStatus } from '@/apis/bots/objects'
import type { ChatPlatform } from '@/apis/deployments/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { FeedbackMessage } from '@/components/ui/FeedbackMessage'
import { Field, Input, Select } from '@/components/ui/Field'
import { platformNames } from '@/pages/deployment/constants/platformNames'
import type { MutationState } from '@/shared/types/MutationState'

interface CreateDeploymentFormProps {
  botStatus: BotStatus
  platform: ChatPlatform
  externalBotId: string
  authorizedRequesterId: string
  createState: MutationState
  onPlatformChange: (value: ChatPlatform) => void
  onExternalBotIdChange: (value: string) => void
  onAuthorizedRequesterIdChange: (value: string) => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

export function CreateDeploymentForm(props: CreateDeploymentFormProps) {
  const needsExternalId = props.platform !== 'web_sandbox'
  const submitting = props.createState.status === 'submitting'

  return (
    <form onSubmit={props.onSubmit}>
      <Card className="sticky top-8 grid gap-5 p-6">
        <span className="grid size-10 place-items-center rounded-xl bg-indigo-400/10 text-indigo-200">
          <ShieldCheck className="size-5" />
        </span>
        <div>
          <h2 className="font-semibold text-white">新建部署配置</h2>
          <p className="mt-2 text-xs leading-5 text-slate-600">同一个 Bot 在同一平台只能有一条记录。</p>
        </div>
        <Field label="平台">
          <Select
            value={props.platform}
            onChange={(event) => props.onPlatformChange(event.target.value as ChatPlatform)}
          >
            {Object.entries(platformNames).map(([value, label]) => (
              <option key={value} value={value}>{label}</option>
            ))}
          </Select>
        </Field>
        {needsExternalId ? (
          <Field
            label={props.platform === 'onebot_v11' ? 'SnowLuma 登录 QQ 号' : 'External Bot ID'}
            hint={props.platform === 'onebot_v11'
              ? '只用于确认连接的是这一个 QQ 账号。'
              : 'QQ 平台部署必须提供真实外部 ID。'}
          >
            <Input
              value={props.externalBotId}
              onChange={(event) => props.onExternalBotIdChange(event.target.value)}
            />
          </Field>
        ) : null}
        {props.platform === 'onebot_v11' ? (
          <Field
            label="授权操作 QQ"
            hint="只有这个 QQ 可以通过私聊执行 /research 资料任务；其他 QQ 仍可普通聊天。"
          >
            <Input
              inputMode="numeric"
              value={props.authorizedRequesterId}
              onChange={(event) => props.onAuthorizedRequesterIdChange(event.target.value)}
            />
          </Field>
        ) : null}
        <FeedbackMessage state={props.createState} />
        <Button
          disabled={
            submitting
            || props.botStatus === 'draft'
            || (needsExternalId && !props.externalBotId.trim())
            || (props.platform === 'onebot_v11' && !props.authorizedRequesterId.trim())
          }
        >
          <CheckCircle2 className="size-4" />
          {submitting ? '正在创建…' : '创建部署配置'}
        </Button>
        {props.botStatus === 'draft' ? (
          <p className="text-xs text-amber-200">请先完成人设，使 Bot 进入 Ready 状态。</p>
        ) : null}
      </Card>
    </form>
  )
}
