import { useState } from 'react'
import type { GetConnectionStatusResponse } from '@/apis/system/GetConnectionStatusMessage'
import { SaveModelKeyMessage, type ModelKeyPurpose } from '@/apis/system/SaveModelKeyMessage'
import { TestModelKeyMessage } from '@/apis/system/TestModelKeyMessage'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Field, Input } from '@/components/ui/Field'

const keyKinds: ReadonlyArray<{ purpose: ModelKeyPurpose; label: string; use: string }> = [
  { purpose: 'chat', label: 'Bot 聊天 Key', use: '用于沙盒试聊与 QQ 私聊回复。' },
  { purpose: 'assistant', label: '平台辅助 Key', use: '用于生成人设、资料摘要和 QQ 空间说说草稿。' },
]

function ModelKeyRow({
  purpose,
  label,
  use,
  configured,
  stored,
  onSaved,
}: {
  purpose: ModelKeyPurpose
  label: string
  use: string
  configured: boolean
  stored: boolean
  onSaved: () => void
}) {
  const [apiKey, setApiKey] = useState('')
  const [busy, setBusy] = useState<'idle' | 'saving' | 'testing'>('idle')
  const [message, setMessage] = useState<string | null>(null)

  async function save(): Promise<void> {
    if (apiKey.trim().length < 10) {
      setMessage('请输入至少 10 个字符的 Key')
      return
    }
    setBusy('saving')
    setMessage(null)
    try {
      await new SaveModelKeyMessage(purpose, apiKey.trim()).send()
      setApiKey('')
      setMessage('已保存到本机；新请求立即使用这个 Key。')
      onSaved()
    } catch (problem) {
      setMessage(problem instanceof Error ? problem.message : '保存失败')
    } finally {
      setBusy('idle')
    }
  }

  async function test(): Promise<void> {
    setBusy('testing')
    setMessage(null)
    try {
      const result = await new TestModelKeyMessage(purpose).send()
      setMessage(result.detail)
    } catch (problem) {
      setMessage(problem instanceof Error ? problem.message : '连接测试失败')
    } finally {
      setBusy('idle')
    }
  }

  const source = stored ? '平台内已保存' : configured ? '使用启动环境' : '尚未配置'

  return <div className="grid gap-3 rounded-2xl border border-white/10 bg-slate-950/25 p-4">
    <div className="flex flex-wrap items-center justify-between gap-2">
      <h3 className="font-semibold text-white">{label}</h3>
      <span className="text-xs text-cyan-200">{source}</span>
    </div>
    <p className="text-sm text-slate-400">{use}</p>
    <Field label="填写或更换 Key" hint="保存后清空输入框，页面不会显示已保存的明文。">
      <Input type="password" autoComplete="off" value={apiKey} onChange={(event) => setApiKey(event.target.value)} placeholder="输入 DeepSeek API Key" />
    </Field>
    <div className="flex flex-wrap gap-2">
      <Button type="button" disabled={busy !== 'idle' || !apiKey.trim()} onClick={() => void save()}>{busy === 'saving' ? '保存中…' : '保存 Key'}</Button>
      <Button type="button" variant="secondary" disabled={busy !== 'idle' || !configured} onClick={() => void test()}>{busy === 'testing' ? '测试中…' : '测试连接'}</Button>
    </div>
    {message ? <p role="status" className="text-sm text-slate-200">{message}</p> : null}
  </div>
}

export function ModelKeysPanel({
  config,
  onSaved,
}: {
  config: GetConnectionStatusResponse | null
  onSaved: () => void
}) {
  return <Card className="grid gap-4 p-5">
    <div>
      <h2 className="text-lg font-semibold text-white">模型与密钥</h2>
      <p className="mt-1 text-sm leading-6 text-slate-400">两套 Key 分开使用。平台内保存的 Key 优先；未保存时才读取启动环境。测试会向 DeepSeek 发起一次模型列表请求。</p>
    </div>
    <div className="grid gap-4 lg:grid-cols-2">
      {keyKinds.map((item) => <ModelKeyRow
        key={item.purpose}
        {...item}
        configured={item.purpose === 'chat' ? config?.deepSeekKeyConfigured ?? false : config?.assistantDeepSeekKeyConfigured ?? false}
        stored={item.purpose === 'chat' ? config?.chatKeyStored ?? false : config?.assistantKeyStored ?? false}
        onSaved={onSaved}
      />)}
    </div>
  </Card>
}
