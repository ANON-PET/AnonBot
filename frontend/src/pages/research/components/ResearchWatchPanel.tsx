import { ExternalLink, RefreshCw, Trash2 } from 'lucide-react'
import type { DiscoveredResearchSource, ResearchCandidate, ResearchWatch } from '@/apis/research/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Input, Select } from '@/components/ui/Field'
import { platformLabels } from '@/pages/research/constants/platformLabels'
import { useResearchWatchPanel } from '@/pages/research/hooks/useResearchWatchPanel'
import { formatDate } from '@/shared/functions/formatDate'

export function ResearchWatchPanel({ onChoose }: { onChoose: (candidate: DiscoveredResearchSource) => void }) {
  const page = useResearchWatchPanel()
  const { state, reload } = page.resource
  const watches = state.status === 'ready' ? state.value.watches : []
  const candidates = state.status === 'ready' ? state.value.candidates : []

  return <section className="grid gap-4">
    <div className="flex flex-wrap items-end justify-between gap-3">
      <div>
        <h2 className="text-lg font-semibold text-white">每日公开内容关注</h2>
        <p className="mt-1 text-sm text-slate-400">后端运行期间每天检查一次；失败后最早一小时重试。新关注通常会在一分钟内首次检查。</p>
      </div>
      <Button variant="secondary" onClick={reload}><RefreshCw className="size-4" />刷新候选</Button>
    </div>

    <Card className="p-5">
      <form className="grid gap-4 md:grid-cols-[10rem_minmax(0,1fr)_minmax(0,1fr)_auto] md:items-end" onSubmit={page.actions.create}>
        <label className="grid gap-2 text-sm text-slate-200">平台
          <Select value={page.form.platform} onChange={(event) => page.actions.setPlatform(event.target.value as 'bilibili' | 'heybox')}>
            <option value="bilibili">{platformLabels.bilibili}</option>
            <option value="heybox">{platformLabels.heybox}</option>
          </Select>
        </label>
        <label className="grid gap-2 text-sm text-slate-200">必须包含的关键词
          <Input value={page.form.query} maxLength={100} onChange={(event) => page.actions.setQuery(event.target.value)} placeholder="例如：独立游戏" />
        </label>
        <label className="grid gap-2 text-sm text-slate-200">偏好词，可选
          <Input value={page.form.preference} maxLength={200} onChange={(event) => page.actions.setPreference(event.target.value)} placeholder="例如：深度评测" />
        </label>
        <Button disabled={!page.form.query.trim() || page.form.busy}>添加每日关注</Button>
      </form>
      {page.form.error ? <p role="alert" className="mt-3 text-sm text-rose-200">{page.form.error}</p> : null}
    </Card>

    {state.status === 'loading' ? <p className="text-sm text-slate-400">正在读取关注与候选…</p> : null}
    {state.status === 'error' ? <p role="alert" className="text-sm text-rose-200">{state.message}</p> : null}
    {state.status === 'ready' ? <div className="grid gap-4 lg:grid-cols-[minmax(0,.75fr)_minmax(0,1.25fr)]">
      <Card className="grid content-start gap-3 p-5">
        <h3 className="font-semibold text-white">已设关注 · {watches.length}</h3>
        {watches.length === 0 ? <p className="text-sm text-slate-400">添加关注后，后端会定期寻找候选。</p> : watches.map((watch) =>
          <WatchCard key={watch.id} watch={watch} busy={page.form.busy} onDelete={page.actions.remove} />
        )}
      </Card>
      <Card className="grid content-start gap-3 p-5">
        <h3 className="font-semibold text-white">相关候选 · {candidates.length}</h3>
        <p className="text-xs leading-5 text-slate-400">匹配词数量只表示标题和简介的文本相关性，不代表已阅读原文或证明内容质量。公开 @ 提醒需要另行配置平台账号并经你逐条确认。</p>
        {candidates.length === 0 ? <p className="text-sm text-slate-400">还没有候选。可先使用上方即时搜索，或稍后刷新。</p> : candidates.map((candidate) =>
          <CandidateCard key={candidate.id} candidate={candidate} onChoose={onChoose} />
        )}
      </Card>
    </div> : null}
  </section>
}

function WatchCard({ watch, busy, onDelete }: {
  watch: ResearchWatch
  busy: boolean
  onDelete: (id: number) => void
}) {
  return <div className="rounded-xl border border-white/10 p-3">
    <div className="flex items-start justify-between gap-3">
      <div>
        <strong className="text-sm text-white">{platformLabels[watch.platform]} · {watch.query}</strong>
        <p className="mt-1 text-xs text-slate-400">偏好：{watch.preference || '未填写'}<br />最近成功：{watch.lastCheckedAt ? formatDate(watch.lastCheckedAt) : '尚未完成'}</p>
        {watch.lastError ? <p role="status" className="mt-2 text-xs leading-5 text-amber-200">最近失败：{watch.lastError}</p> : null}
      </div>
      <button type="button" disabled={busy} className="text-rose-200" aria-label={`删除 ${watch.query} 的每日关注`} onClick={() => void onDelete(watch.id)}><Trash2 className="size-4" /></button>
    </div>
  </div>
}

function CandidateCard({ candidate, onChoose }: {
  candidate: ResearchCandidate
  onChoose: (value: DiscoveredResearchSource) => void
}) {
  const source = candidate.source
  return <div className="rounded-xl border border-white/10 bg-black/10 p-3">
    <p className="text-xs text-cyan-200">{platformLabels[source.platform]} · 匹配 {candidate.matchCount} 个词 · {formatDate(candidate.createdAt)}</p>
    <h4 className="mt-1 text-sm font-medium text-white">{source.title}</h4>
    {source.description ? <p className="mt-1 line-clamp-2 text-xs leading-5 text-slate-400">{source.description}</p> : null}
    <div className="mt-3 flex flex-wrap gap-3">
      <a className="inline-flex items-center gap-1 text-xs text-cyan-200" href={source.sourceUrl} target="_blank" rel="noreferrer">核对原文<ExternalLink className="size-3.5" /></a>
      <button type="button" className="text-xs text-indigo-200" onClick={() => onChoose({ source, matchedTerms: [] })}>填入资料卡</button>
    </div>
  </div>
}
