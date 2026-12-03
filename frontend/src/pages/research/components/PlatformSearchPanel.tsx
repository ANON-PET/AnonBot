import { Clipboard, ExternalLink, Search, Sparkles } from 'lucide-react'
import { useState } from 'react'
import { DiscoverResearchSourcesMessage } from '@/apis/research/DiscoverResearchSourcesMessage'
import type { DiscoveredResearchSource, ResearchPlatform } from '@/apis/research/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Input, Select } from '@/components/ui/Field'
import { platformLabels } from '@/pages/research/constants/platformLabels'
import { buildPlatformSearchUrl } from '@/pages/research/functions/buildPlatformSearchUrl'
import { mergeDiscoveredSources } from '@/pages/research/functions/mergeDiscoveredSources'

export function PlatformSearchPanel({ onChoose }: { onChoose: (source: DiscoveredResearchSource) => void }) {
  const [platform, setPlatform] = useState<'bilibili' | 'heybox'>('bilibili')
  const [query, setQuery] = useState('')
  const [preference, setPreference] = useState('')
  const [copied, setCopied] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [results, setResults] = useState<DiscoveredResearchSource[] | null>(null)
  const searchUrl = buildPlatformSearchUrl(platform, query)

  async function discover(): Promise<void> {
    await discoverPlatforms([platform])
  }

  async function discoverPlatforms(platforms: Array<'bilibili' | 'heybox'>): Promise<void> {
    if (!query.trim()) return
    setLoading(true)
    setError(null)
    setResults(null)
    try {
      const responses = await Promise.allSettled(platforms.map((sourcePlatform) =>
        new DiscoverResearchSourcesMessage(sourcePlatform, query.trim(), preference.trim()).send()
      ))
      const succeeded = responses.flatMap((response) => response.status === 'fulfilled' ? [response.value.sources] : [])
      if (succeeded.length === 0) throw responses[0]?.status === 'rejected' ? responses[0].reason : new Error('内容发现失败')
      setResults(mergeDiscoveredSources(succeeded))
      const failures = responses.flatMap((response, index) => response.status === 'rejected'
        ? [`${platforms[index] === 'bilibili' ? 'B站' : '小黑盒'}：${response.reason instanceof Error ? response.reason.message : '暂时不可用'}`]
        : [])
      if (failures.length > 0) setError(`部分平台未返回结果。${failures.join('；')}`)
    } catch (problem) {
      setError(problem instanceof Error ? problem.message : '内容发现失败')
    } finally {
      setLoading(false)
    }
  }

  async function openSearch(): Promise<void> {
    if (!query.trim()) return
    setCopied(false)
    if (searchUrl) {
      window.open(searchUrl, '_blank', 'noopener,noreferrer')
    } else {
      await navigator.clipboard.writeText(query.trim())
      setCopied(true)
    }
  }

  return (
    <Card className="grid gap-4 p-5">
      <div className="grid gap-4 md:grid-cols-[10rem_minmax(0,1fr)]">
        <label className="grid gap-2 text-sm text-slate-200"><span className="font-medium">发现平台</span><Select value={platform} onChange={(event) => { setPlatform(event.target.value as 'bilibili' | 'heybox'); setResults(null); setCopied(false) }}><option value="bilibili">{platformLabels.bilibili}</option><option value="heybox">{platformLabels.heybox}</option></Select></label>
        <label className="grid gap-2 text-sm text-slate-200"><span className="font-medium">必须包含的关键词</span><Input value={query} maxLength={100} onChange={(event) => setQuery(event.target.value)} placeholder="例如：独立游戏、游戏测评" /></label>
      </div>
      <label className="grid gap-2 text-sm text-slate-200"><span className="font-medium">偏好词，可选</span><Input value={preference} maxLength={200} onChange={(event) => setPreference(event.target.value)} placeholder="例如：深度评测、玩法分析；用空格分隔" /></label>
      <div className="flex flex-wrap gap-3">
        <Button type="button" disabled={!query.trim() || loading} onClick={() => void discover()}><Sparkles className="size-4" />{loading ? '查找中…' : '发现当前平台'}</Button>
        <Button type="button" variant="secondary" disabled={!query.trim() || loading} onClick={() => void discoverPlatforms(['bilibili', 'heybox'])}>同时找两个平台</Button>
        <Button type="button" variant="secondary" disabled={!query.trim()} onClick={openSearch}>{searchUrl ? <ExternalLink className="size-4" /> : <Clipboard className="size-4" />}{searchUrl ? '打开平台搜索' : copied ? '关键词已复制' : '复制后去客户端搜索'}</Button>
      </div>
      <p className="text-xs leading-5 text-slate-400"><Search className="mr-1 inline size-3.5" />B站从公开搜索流查找；小黑盒从公开游戏资讯流按关键词筛选。结果按匹配词数量排序并去重；这里只依据标题与简介初筛，不能代表已观看视频或判断内容质量。</p>
      {error ? <p role="alert" className="rounded-xl border border-rose-400/20 p-3 text-sm text-rose-200">{error}</p> : null}
      {results?.length === 0 ? <p className="text-sm text-slate-300">这批公开内容没有匹配项。换一个关键词，或打开平台搜索后手动选择。</p> : null}
      {results && results.length > 0 ? <div className="grid gap-3 md:grid-cols-2" aria-label="发现结果">{results.map(({ source, matchedTerms }) => <div key={source.sourceUrl} className="rounded-xl border border-white/10 bg-slate-950/35 p-4"><p className="text-xs text-cyan-200">{matchedTerms.join(' · ')}</p><h3 className="mt-2 font-medium text-white">{source.title}</h3>{source.description ? <p className="mt-2 line-clamp-3 text-sm text-slate-300">{source.description}</p> : null}<div className="mt-4 flex flex-wrap gap-2"><Button type="button" variant="secondary" onClick={() => onChoose({ source, matchedTerms })}>填入资料卡</Button><a className="inline-flex items-center gap-1 text-sm text-cyan-200" href={source.sourceUrl} target="_blank" rel="noreferrer">查看原文<ExternalLink className="size-4" /></a></div></div>)}</div> : null}
    </Card>
  )
}
