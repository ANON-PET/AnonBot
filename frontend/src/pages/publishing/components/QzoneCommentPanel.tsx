import { useQzoneCommentPanel } from '@/pages/publishing/hooks/useQzoneCommentPanel'
import { Card } from '@/components/ui/Card'
import { Button } from '@/components/ui/Button'
import { Input, Select } from '@/components/ui/Field'
import { formatDate } from '@/shared/functions/formatDate'

const kindLabels = {
  own_reply: '回复自己说说下的评论',
  allowed_comment: '评论白名单用户的说说',
  allowed_reply: '回复白名单用户说说下的评论',
}
const statusLabels = {
  draft: '待审核', approved: '已确认，等候发送', sending: '发送中',
  published: 'SnowLuma 已确认', failed: '结果不明，请人工核对',
}

export function QzoneCommentPanel() {
  const page = useQzoneCommentPanel()
  const { form, data, actions } = page
  return <section className="grid gap-5">
    <div><h2 className="text-xl font-semibold text-white">QQ 空间评论</h2>
      <p className="mt-1 text-sm text-slate-400">每条评论先保存为草稿，核对后确认，到设定时间才尝试发送。回复自己的说说无需白名单；评论他人的说说仅限白名单 QQ。</p></div>
    {page.error ? <p role="alert" className="text-sm text-rose-200">{page.error}</p> : null}
    {page.resource.state.status === 'error' ? <p role="alert" className="text-sm text-rose-200">{page.resource.state.message}</p> : null}
    <Card className="grid gap-4 p-5">
      <h3 className="font-semibold text-white">可评论的 QQ 白名单</h3>
      <form className="flex flex-wrap gap-3" onSubmit={(event) => void actions.addAllowed(event)}>
        <Input className="min-w-48 flex-1" inputMode="numeric" value={form.allowedQq} onChange={(event) => actions.setAllowedQq(event.target.value)} placeholder="输入对方 QQ 数字号" />
        <Button disabled={page.busy}>加入白名单</Button>
      </form>
      <div className="flex flex-wrap gap-2">{data?.allowedAccounts.map((qq) =>
        <span key={qq} className="inline-flex items-center gap-2 rounded-full border border-white/15 px-3 py-1 text-sm text-slate-200">{qq}
          <button type="button" disabled={page.busy} aria-label={`移除 ${qq}`} onClick={() => void actions.removeAllowed(qq)} className="text-rose-200">移除</button></span>
      )}{data?.allowedAccounts.length === 0 ? <span className="text-sm text-slate-400">名单为空</span> : null}</div>
    </Card>
    <Card className="grid gap-4 p-5">
      <h3 className="font-semibold text-white">写评论草稿</h3>
      <form className="grid gap-4" onSubmit={(event) => void actions.create(event)}>
        <label className="grid gap-2 text-sm text-slate-200">评论类型<Select value={form.kind} onChange={(event) => actions.setKind(event.target.value as typeof form.kind)}>
          {Object.entries(kindLabels).map(([key, label]) => <option key={key} value={key}>{label}</option>)}</Select></label>
        <p className="text-xs text-slate-400">当前发布 QQ：{data?.publisherAccount ?? '未配置'}</p>
        {form.kind === 'own_reply' && !data?.publisherAccount ? <label className="grid gap-2 text-sm text-slate-200">你的 Bot 部署 QQ<Input inputMode="numeric" value={form.targetQq} onChange={(event) => actions.setTargetQq(event.target.value)} placeholder="填写部署页绑定的 QQ 号" /></label> : null}
        {form.kind !== 'own_reply' ? <label className="grid gap-2 text-sm text-slate-200">说说所属 QQ<Select value={form.targetQq} onChange={(event) => actions.setTargetQq(event.target.value)}>
          <option value="">选择白名单 QQ</option>{data?.allowedAccounts.map((qq) => <option key={qq} value={qq}>{qq}</option>)}</Select></label> : null}
        <div><Button type="button" variant="secondary" disabled={!data?.publisherAccount || page.remoteStatus === 'loading'} onClick={() => void actions.browsePosts()}>{page.remoteStatus === 'loading' ? '读取中…' : '读取这个 QQ 的说说'}</Button></div>
        {page.remotePosts.length > 0 ? <div className="grid max-h-48 gap-2 overflow-y-auto rounded-xl border border-white/10 p-3">
          {page.remotePosts.map((post) => <button type="button" key={post.postId} onClick={() => void actions.choosePost(post.postId)} className="rounded-lg border border-white/10 p-2 text-left text-sm text-slate-200 hover:border-cyan-300/50">{post.content.slice(0, 100) || '(无文字)'} · {post.commentCount} 条评论</button>)}
        </div> : null}
        <label className="grid gap-2 text-sm text-slate-200">说说 ID<Input value={form.postId} maxLength={100} onChange={(event) => actions.setPostId(event.target.value)} placeholder="从 QQ 空间说说详情获取 tid" /></label>
        {page.remoteComments.length > 0 && form.kind !== 'allowed_comment' ? <div className="grid max-h-48 gap-2 overflow-y-auto rounded-xl border border-white/10 p-3">
          <p className="text-xs text-slate-400">选择要回复的一级评论；这里仅显示 SnowLuma 返回的第一页。</p>
          {page.remoteComments.map((comment) => <button type="button" key={comment.commentId} onClick={() => actions.chooseParent(comment)} className="rounded-lg border border-white/10 p-2 text-left text-sm text-slate-200 hover:border-cyan-300/50">{comment.authorName}（{comment.authorUin}）：{comment.content.slice(0, 100)}</button>)}
        </div> : null}
        {form.kind !== 'allowed_comment' ? <div className="grid gap-3 sm:grid-cols-2">
          <label className="grid gap-2 text-sm text-slate-200">一级评论 ID<Input value={form.parentCommentId} maxLength={100} onChange={(event) => actions.setParentCommentId(event.target.value)} /></label>
          <label className="grid gap-2 text-sm text-slate-200">一级评论者 QQ<Input inputMode="numeric" value={form.parentAuthorQq} onChange={(event) => actions.setParentAuthorQq(event.target.value)} /></label>
        </div> : null}
        <label className="grid gap-2 text-sm text-slate-200">评论内容<textarea className="ui-control min-h-28 p-3" maxLength={1000} value={form.content} onChange={(event) => actions.setContent(event.target.value)} /></label>
        <label className="grid gap-2 text-sm text-slate-200">发送时间<Input type="datetime-local" value={form.scheduledAt} onChange={(event) => actions.setScheduledAt(event.target.value)} /></label>
        <div><Button disabled={page.busy}>保存评论草稿</Button></div>
      </form>
    </Card>
    <Card className="grid gap-3 p-5"><h3 className="font-semibold text-white">待审核与历史</h3>
      {data?.comments.length === 0 ? <p className="text-sm text-slate-400">尚无评论草稿。</p> : null}
      {data?.comments.map((draft) => <article key={draft.id} className="grid gap-2 rounded-xl border border-white/10 p-4">
        <p className="text-sm text-cyan-200">{kindLabels[draft.kind]} · {statusLabels[draft.status]}</p>
        <p className="text-xs text-slate-400">目标 QQ {draft.targetUin} · 说说 {draft.postId}{draft.parentCommentId ? ` · 父评论 ${draft.parentCommentId} / ${draft.parentAuthorUin}` : ''} · 计划 {formatDate(draft.scheduledAt)}</p>
        <p className="whitespace-pre-wrap text-sm text-white">{draft.content}</p>
        {draft.failureReason ? <p className="text-xs text-amber-200">{draft.failureReason}</p> : null}
        {draft.remoteCommentId ? <p className="text-xs text-slate-400">远端评论 ID：{draft.remoteCommentId}</p> : null}
        {draft.status === 'draft' ? <label className="flex gap-2 text-xs text-slate-200"><input type="checkbox" checked={page.checkedIds.includes(draft.id)} onChange={(event) => actions.setCheckedIds((current) => event.target.checked ? [...current, draft.id] : current.filter((id) => id !== draft.id))} />我已核对目标、内容和时间，同意到时发送</label> : null}
        <div className="flex gap-2">{draft.status === 'draft' ? <Button disabled={page.busy || !page.checkedIds.includes(draft.id)} onClick={() => void actions.approve(draft.id)}>确认这一条</Button> : null}
          {['draft', 'approved', 'failed'].includes(draft.status) ? <Button variant="danger" disabled={page.busy} onClick={() => void actions.remove(draft.id)}>删除</Button> : null}</div>
      </article>)}
    </Card>
  </section>
}
