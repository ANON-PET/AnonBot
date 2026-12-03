import { Clipboard, LockKeyhole } from 'lucide-react'
import { useMemo, useState } from 'react'
import type { OneBotDeploymentSetup } from '@/apis/deployments/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { buildSnowLumaConfig } from '@/pages/deployment/functions/buildSnowLumaConfig'
import type { MutationState } from '@/shared/types/MutationState'

export function SnowLumaSetupPanel({
  setup,
  configState,
  onRetry,
}: {
  setup: OneBotDeploymentSetup
  configState: MutationState
  onRetry: () => void
}) {
  const config = useMemo(() => buildSnowLumaConfig(setup), [setup])
  const [copied, setCopied] = useState(false)

  async function copyConfig(): Promise<void> {
    await navigator.clipboard.writeText(config)
    setCopied(true)
  }

  return (
    <Card className="grid gap-4 border-cyan-300/20 p-6">
      <div className="flex items-start justify-between gap-4">
        <div>
          <div className="flex items-center gap-2 text-cyan-100">
            <LockKeyhole className="size-5" />
            <h2 className="font-semibold">SnowLuma 一次性连接配置</h2>
          </div>
          <p className="mt-2 text-sm leading-6 text-slate-400">
            当前只启用 QQ 私聊。群聊类型已保留，但本版本不会处理或回复群消息。
          </p>
        </div>
        <Button type="button" variant="secondary" onClick={copyConfig}>
          <Clipboard className="size-4" />
          {copied ? '已复制' : '复制配置'}
        </Button>
      </div>
      <div className="flex flex-wrap items-center gap-3 text-sm">
        <span className={configState.status === 'success' ? 'text-emerald-300' : 'text-amber-200'}>
          {configState.status === 'submitting'
            ? '正在写入 SnowLuma 配置…'
            : configState.status === 'success'
              ? configState.message
              : configState.status === 'error'
                ? `尚未自动写入：${configState.message}`
                : '等待写入 SnowLuma 配置'}
        </span>
        {configState.status === 'error' ? (
          <Button type="button" variant="secondary" onClick={onRetry}>重试写入</Button>
        ) : null}
      </div>
      <pre className="max-h-96 overflow-auto rounded-2xl border border-white/10 bg-black/30 p-4 text-xs leading-5 text-slate-300">
        {config}
      </pre>
      <p className="text-xs leading-5 text-amber-200/80">
        自动写入仅在本机 Windows、SnowLuma 停止时进行。现有配置会先备份，并只更新 AnonBot 连接。下方 JSON 是手动备用片段；已有账号配置时应合并 wsClients，不要整文件覆盖。连接令牌只显示一次；不要截图公开或提交到源码包。
      </p>
    </Card>
  )
}
