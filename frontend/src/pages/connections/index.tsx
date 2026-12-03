import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { ArrowRight, RefreshCw } from 'lucide-react'
import { GetConnectionStatusMessage, type GetConnectionStatusResponse } from '@/apis/system/GetConnectionStatusMessage'
import { DiscoverResearchSourcesMessage } from '@/apis/research/DiscoverResearchSourcesMessage'
import { GetBotDetailMessage } from '@/apis/bots/GetBotDetailMessage'
import { ListMyBotsMessage } from '@/apis/bots/ListMyBotsMessage'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { PageHeader } from '@/shared/components/PageHeader'
import { ConnectionSetupGuide } from '@/pages/connections/components/ConnectionSetupGuide'
import { ModelKeysPanel } from '@/pages/connections/components/ModelKeysPanel'
import { useAsyncResource } from '@/shared/hooks/useAsyncResource'

type ConnectionState =
  | { status: 'loading' }
  | { status: 'error'; message: string }
  | { status: 'ready'; value: GetConnectionStatusResponse }

export default function ConnectionsPage() {
  const [state, setState] = useState<ConnectionState>({ status: 'loading' })
  const [discoveryCheck, setDiscoveryCheck] = useState<'idle' | 'checking' | 'passed' | 'failed'>('idle')
  const [discoveryMessage, setDiscoveryMessage] = useState('')
  const [chosenBotId, setChosenBotId] = useState<number | null>(null)
  const bots = useAsyncResource(() => new ListMyBotsMessage().send(), [])
  const botList = bots.state.status === 'ready' ? bots.state.value.bots : []
  const selectedBotId = chosenBotId !== null && botList.some((bot) => bot.id === chosenBotId)
    ? chosenBotId : botList[0]?.id ?? null
  const selectedBot = useAsyncResource(
    () => selectedBotId === null ? Promise.resolve(null) : new GetBotDetailMessage(selectedBotId).send(),
    [selectedBotId],
  )
  const qqDeployment = selectedBot.state.status === 'ready'
    ? selectedBot.state.value?.deployments.find((deployment) => deployment.platform === 'onebot_v11')
    : undefined

  const refresh = useCallback(async () => {
    setState({ status: 'loading' })
    try {
      const response = await new GetConnectionStatusMessage().send()
      setState({ status: 'ready', value: response })
    } catch (error) {
      setState({ status: 'error', message: error instanceof Error ? error.message : '无法读取连接状态' })
    }
  }, [])

  useEffect(() => { void refresh() }, [refresh])

  async function testDiscovery(): Promise<void> {
    setDiscoveryCheck('checking')
    setDiscoveryMessage('')
    try {
      const response = await new DiscoverResearchSourcesMessage('bilibili', '游戏', '').send()
      setDiscoveryCheck('passed')
      setDiscoveryMessage(`B站订阅源已响应，找到 ${response.sources.length} 条符合测试词的候选。`)
    } catch (error) {
      setDiscoveryCheck('failed')
      setDiscoveryMessage(error instanceof Error ? error.message : 'B站订阅源测试失败')
    }
  }

  const config = state.status === 'ready' ? state.value : null
  const botPath = selectedBotId === null ? '/dashboard' : `/bots/${selectedBotId}`
  const rows = [
    {
      title: '后端与数据库',
      status: state.status === 'ready' ? '已连通' : state.status === 'loading' ? '检测中' : '未连通',
      detail: state.status === 'ready' ? '已通过登录身份与数据库查询。' : '检查后端终端、PostgreSQL 和本地端口。',
      to: '/dashboard', action: '返回工作台',
    },
    {
      title: 'Bot 聊天模型',
      status: config ? (!config.primaryModel || (config.primaryModel === 'deepseek' && !config.deepSeekKeyConfigured) ? '缺少配置' : '已配置，未实测') : '待检测',
      detail: config ? `当前选择 ${config.primaryModel ?? '无效模式'}；可在本页填写聊天 Key，随后在沙盒试聊。` : '请先连接后端，再填写聊天 Key。',
      to: selectedBotId === null ? '/dashboard' : `${botPath}/sandbox`, action: '打开沙盒试聊',
    },
    {
      title: '平台辅助生成',
      status: config ? (config.assistantDeepSeekKeyConfigured ? '已配置，未实测' : '缺少配置') : '待检测',
      detail: '生成人设草案、资料摘要与空间文案使用独立 DeepSeek Key，可在本页填写并立即生效。',
      to: selectedBotId === null ? '/dashboard' : `${botPath}/persona`, action: '打开人设编辑',
    },
    {
      title: 'Ollama 消息整理',
      status: config ? (config.ollamaCondenserEnabled ? '已启用，未实测' : '已关闭') : '待检测',
      detail: '仅用于整理上下文；启用不代表本地模型已经启动。',
      to: botPath, action: '查看 Bot',
    },
    {
      title: 'B站与小黑盒发现',
      status: discoveryCheck === 'passed' ? '本次测试已响应' : discoveryCheck === 'failed' ? '本次测试失败' : '需实际搜索',
      detail: 'RSSHub 可达性取决于当前网络。失败时可切换镜像或本机 RSSHub，也可打开平台搜索。',
      to: '/research', action: '打开资料侦察站',
    },
    {
      title: 'SnowLuma QQ 私聊',
      status: selectedBot.state.status === 'loading' ? '读取中' : qqDeployment?.status === 'running' ? 'WebSocket 已连接' : qqDeployment ? `当前 ${qqDeployment.status}` : '尚无 QQ 部署',
      detail: qqDeployment?.lastError ? `最近错误：${qqDeployment.lastError}` : qqDeployment?.lastConnectedAt ? '曾建立连接；QQ 登录与消息回复仍需用真实私聊确认。' : '连接状态属于当前选择的 Bot；QQ 登录由你在 Windows 上完成。',
      to: selectedBotId === null ? '/dashboard' : `${botPath}/deploy`, action: '查看部署诊断',
    },
    {
      title: 'QQ 空间发布',
      status: config?.qzonePublisherConfigured ? '已配置，未实测' : '未配置',
      detail: '发送通道只在后端启动时读取；修改 SnowLuma 配置后须重启后端。草稿和逐条审批可先完成，实际发送仍需核对登录 QQ。',
      to: '/publishing', action: '打开发布台',
    },
  ]

  return <div className="grid gap-8">
    <PageHeader eyebrow="Connections" title="连接与设置" description="这里汇总本地运行状态与下一步入口。配置存在不等于外部服务已经连通。" actions={<Button variant="secondary" onClick={() => { void refresh(); bots.reload(); selectedBot.reload() }}><RefreshCw className="size-4" />重新检查</Button>} />
    {botList.length > 1 ? <label className="grid max-w-xs gap-2 text-sm text-slate-200">查看哪个 Bot 的 QQ 状态<select className="ui-control min-h-10 px-3 text-white" value={selectedBotId ?? ''} onChange={(event) => setChosenBotId(Number(event.target.value))}>{botList.map((bot) => <option key={bot.id} value={bot.id}>{bot.name}</option>)}</select></label> : null}
    {bots.state.status === 'error' ? <p role="alert" className="text-sm text-rose-200">Bot 列表读取失败：{bots.state.message}</p> : null}
    {selectedBot.state.status === 'error' ? <p role="alert" className="text-sm text-rose-200">QQ 状态读取失败：{selectedBot.state.message}</p> : null}
    {state.status === 'error' ? <p role="alert" className="rounded-xl border border-rose-400/25 bg-rose-950/30 p-4 text-sm text-rose-200">{state.message}</p> : null}
    <ModelKeysPanel config={config} onSaved={() => { void refresh() }} />
    <div className="grid gap-4 md:grid-cols-2">
      {rows.map((row) => <Card key={row.title} className="flex min-w-0 flex-col gap-3 p-5">
        <div className="flex flex-wrap items-center justify-between gap-2"><h2 className="font-semibold text-white">{row.title}</h2><span className="rounded-full border border-white/10 px-2.5 py-1 text-xs text-cyan-200">{row.status}</span></div>
        <p className="flex-1 text-sm leading-6 text-slate-400">{row.detail}</p>
        <Link className="inline-flex items-center gap-1 text-sm text-cyan-200 hover:text-cyan-100" to={row.to}>{row.action}<ArrowRight className="size-4" /></Link>
      </Card>)}
    </div>
    <Card className="grid gap-3 p-5"><h2 className="font-semibold text-white">B站订阅源连通测试</h2><p className="text-sm leading-6 text-slate-400">点击后才向当前配置的 RSSHub 发起一次公开搜索。失败时不会把“无匹配内容”误报为成功。</p><div><Button variant="secondary" disabled={discoveryCheck === 'checking'} onClick={() => void testDiscovery()}>{discoveryCheck === 'checking' ? '检测中…' : '测试 B站发现'}</Button></div>{discoveryMessage ? <p role="status" className="text-sm text-slate-300">{discoveryMessage}</p> : null}</Card>
    <ConnectionSetupGuide />
  </div>
}
