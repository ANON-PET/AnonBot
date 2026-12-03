import { useResearchMentionPanel } from '@/pages/research/hooks/useResearchMentionPanel'
import { Card } from '@/components/ui/Card'
import { Button } from '@/components/ui/Button'
import { Input, Select } from '@/components/ui/Field'
import { formatDate } from '@/shared/functions/formatDate'

const label = { bilibili: 'B站', heybox: '小黑盒' }
const statusLabel = {
  draft: '等待逐条确认', approved: '已确认，等待本地插件', sending: '发送中',
  published: '评论接口已确认', failed: '结果不明，先核对原帖',
}

export function ResearchMentionPanel() {
  const page = useResearchMentionPanel()
  const { form, actions, data } = page
  return <section className="grid gap-5">
    <div><h2 className="text-xl font-semibold text-white">公开 @ 提醒审核</h2>
      <p className="mt-1 text-sm leading-6 text-slate-400">每日发现会在配置 @ 账号后为新候选生成草稿。你可以修改正文，逐条确认后才交给 Bot 专属账号发表评论。评论成功不等于对方一定收到 @ 通知，首次使用须在两边账号核对。</p></div>
    {page.error ? <p role="alert" className="text-sm text-rose-200">{page.error}</p> : null}
    {page.mentions.state.status === 'error' ? <p role="alert" className="text-sm text-rose-200">{page.mentions.state.message}</p> : null}
    <div className="grid items-start gap-4 lg:grid-cols-2">
      <Card className="grid gap-4 p-5"><h3 className="font-semibold text-white">我的被 @ 账号</h3>
        <form className="grid gap-3" onSubmit={(event) => void actions.saveProfile(event)}>
          <label className="grid gap-2 text-sm text-slate-200">平台<Select value={form.platform} onChange={(event) => actions.setPlatform(event.target.value as typeof form.platform)}><option value="bilibili">B站</option><option value="heybox">小黑盒</option></Select></label>
          <label className="grid gap-2 text-sm text-slate-200">公开账号 ID<Input value={form.accountId} maxLength={64} onChange={(event) => actions.setAccountId(event.target.value)} placeholder="B站 UID / 小黑盒 ID" /></label>
          <label className="grid gap-2 text-sm text-slate-200">显示名称<Input value={form.displayName} maxLength={80} onChange={(event) => actions.setDisplayName(event.target.value)} placeholder="评论中的 @ 名称" /></label>
          <div><Button disabled={page.busy}>保存公开身份</Button></div>
        </form>
        {data?.profiles.map((profile) => <div key={profile.id} className="flex flex-wrap items-center justify-between gap-2 rounded-lg border border-white/10 p-3 text-sm text-slate-200">
          <span>{label[profile.platform]} · @{profile.displayName} · ID {profile.accountId}</span>
          <button type="button" className="text-rose-200" disabled={page.busy} onClick={() => void actions.removeProfile(profile.platform)}>移除</button>
        </div>)}
        <p className="text-xs leading-5 text-slate-400">这里只保存公开账号 ID 和名称；Bot 专属账号由你本人在本机 Edge 网页完成登录。小黑盒 CLI 会使用独立 Edge 窗口并保存自己的本机会话。更改身份后，旧草稿需要删除并重建。</p>
      </Card>
      <Card className="grid gap-4 p-5"><h3 className="font-semibold text-white">本地发送插件</h3>
        <p className="text-sm text-slate-300">B站：{data?.bilibiliConnectorConfigured ? '启动配置已填写，未实测登录' : '尚未配置 OpenCLI 与 Bot UID'}</p>
        <p className="text-sm text-slate-300">小黑盒：{data?.heyboxConnectorConfigured ? 'Edge 登录后的 CLI 已配置，未实测账号' : '尚未配置 xiaoheihe-cli 与 Bot ID'}</p>
        <p className="text-xs leading-5 text-slate-400">本地工具只有在确认草稿后才会尝试公开评论。发送超时或回执不完整时停止自动重试，以免重复评论。配置步骤见项目文档 35。</p>
      </Card>
    </div>
    <Card className="grid gap-4 p-5"><h3 className="font-semibold text-white">从已有候选生成草稿</h3>
      <form className="grid gap-3" onSubmit={(event) => void actions.createDraft(event)}>
        <Select value={form.candidateId} onChange={(event) => actions.setCandidateId(event.target.value)}><option value="">选择候选帖子</option>
          {page.candidates.map((candidate) => <option key={candidate.id} value={candidate.id}>{label[candidate.source.platform as 'bilibili' | 'heybox'] ?? candidate.source.platform} · {candidate.source.title}</option>)}
        </Select>
        <Input value={form.draftText} maxLength={500} onChange={(event) => actions.setDraftText(event.target.value)} placeholder="可选：自写评论；留空则生成带 @ 的待审核草稿" />
        <div><Button disabled={page.busy || !form.candidateId}>生成草稿</Button></div>
      </form>
    </Card>
    <Card className="grid gap-3 p-5"><h3 className="font-semibold text-white">逐条核对</h3>
      {data?.drafts.length === 0 ? <p className="text-sm text-slate-400">还没有公开 @ 草稿。</p> : null}
      {data?.drafts.map((draft) => <article key={draft.id} className="grid gap-3 rounded-xl border border-white/10 p-4">
        <div className="flex flex-wrap items-center justify-between gap-2 text-xs"><span className="text-cyan-200">{label[draft.platform]} · {statusLabel[draft.status]}</span><span className="text-slate-400">{formatDate(draft.createdAt)}</span></div>
        <a href={draft.sourceUrl} target="_blank" rel="noreferrer" className="text-sm text-indigo-200 underline">{draft.title}</a>
        <p className="text-xs text-slate-400">目标：@{draft.displayName}（{draft.accountId}）</p>
        {draft.status === 'draft' ? <textarea className="ui-control min-h-24 p-3 text-sm" maxLength={500} value={form.edits[draft.id] ?? draft.text} onChange={(event) => actions.setEdits((current) => ({ ...current, [draft.id]: event.target.value }))} />
          : <p className="whitespace-pre-wrap text-sm text-white">{draft.text}</p>}
        {draft.failureReason ? <p className="text-xs text-amber-200">{draft.failureReason}</p> : null}
        {draft.remoteCommentId ? <p className="text-xs text-slate-400">远端评论 ID：{draft.remoteCommentId}</p> : null}
        {draft.status === 'draft' ? <label className="flex gap-2 text-xs text-slate-200"><input type="checkbox" checked={form.checked.includes(draft.id)} onChange={(event) => actions.setChecked((current) => event.target.checked ? [...current, draft.id] : current.filter((id) => id !== draft.id))} />我已查看原帖、核对 @ 对象与评论正文，确认公开发布</label> : null}
        <div className="flex flex-wrap gap-2">{draft.status === 'draft' ? <><Button variant="secondary" disabled={page.busy} onClick={() => void actions.saveEdit(draft)}>保存修改</Button><Button disabled={page.busy || !form.checked.includes(draft.id) || (form.edits[draft.id] !== undefined && form.edits[draft.id] !== draft.text)} onClick={() => void actions.approve(draft.id)}>确认发布</Button></> : null}
          {['draft', 'approved', 'failed'].includes(draft.status) ? <Button variant="danger" disabled={page.busy} onClick={() => void actions.remove(draft.id)}>删除</Button> : null}</div>
      </article>)}
    </Card>
  </section>
}
