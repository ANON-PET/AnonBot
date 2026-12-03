import { Bot, FlaskConical, RotateCcw, RefreshCw, Send, User } from 'lucide-react'
import type { FormEvent } from 'react'
import type { ChatMessage, Conversation } from '@/apis/conversations/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { Field, Textarea } from '@/components/ui/Field'
import type {
  ConversationResult,
  GenerationViewState,
} from '@/pages/sandbox/hooks/useSandboxPage'
import { formatDate } from '@/shared/functions/formatDate'

interface ConversationReaderProps {
  conversationId: number | null
  sandboxConversationId: number | null
  conversations: Conversation[]
  messages: ChatMessage[]
  result: ConversationResult
  draft: string
  generation: GenerationViewState
  onDraftChange: (value: string) => void
  onLoad: () => void
  onSelectConversation: (id: number | null) => void
  onSend: (event: FormEvent<HTMLFormElement>) => void
  onRetry: () => void
}

export function ConversationReader(props: ConversationReaderProps) {
  const submitting = props.generation.status === 'submitting'
  const showingSandbox = props.conversationId === props.sandboxConversationId

  return (
    <Card className="min-h-[40rem] overflow-hidden">
      <div className="border-b border-white/[0.07] p-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div><h2 className="font-semibold text-white">试聊与对话记录</h2><p className="mt-1 text-xs text-slate-400">选择会话即可查看，无需查找数字 ID。</p></div>
          <Button type="button" variant="secondary" disabled={props.result.status === 'loading'} onClick={props.onLoad}>
            <RefreshCw className="size-4" />{props.result.status === 'loading' ? '读取中…' : '刷新记录'}
          </Button>
        </div>
        <label className="mt-4 grid gap-2 text-xs text-slate-300">会话<select className="ui-control min-h-10 w-full px-3 text-sm text-white" value={props.conversationId ?? 'sandbox'} onChange={(event) => props.onSelectConversation(event.target.value === 'sandbox' ? null : Number(event.target.value))}><option value={props.sandboxConversationId ?? 'sandbox'}>Web 沙盒{props.sandboxConversationId === null ? '（尚无消息）' : ''}</option>{props.conversations.filter((conversation) => conversation.channel !== 'web_sandbox').map((conversation) => <option key={conversation.id} value={conversation.id}>{conversation.channel === 'qq_private' ? 'QQ 私聊' : 'QQ 群聊'} · {conversation.title}</option>)}</select></label>
        {props.result.status === 'error' ? <p className="mt-3 text-sm text-rose-200">{props.result.message}</p> : null}
      </div>

      <div className="grid min-h-80 content-center gap-4 p-5">
        {props.messages.length === 0 ? (
          <div className="text-center">
            <FlaskConical className="mx-auto size-8 text-slate-700" />
            <p className="mt-3 text-sm text-slate-500">{showingSandbox ? '发送一条消息，开始真实的模型沙盒会话' : '这条会话还没有保存的消息'}</p>
          </div>
        ) : props.messages.map((message) => (
          <MessageBubble key={message.id} message={message} />
        ))}
      </div>

      {showingSandbox ? <div className="border-t border-white/[0.07] p-5">
        {props.generation.status === 'failed' ? (
          <div className="mb-4 flex flex-col gap-3 rounded-xl border border-rose-300/20 bg-rose-400/[0.07] p-3 text-sm text-rose-100 sm:flex-row sm:items-center sm:justify-between">
            <span>{props.generation.message}（尝试 {props.generation.attempts}/3）</span>
            {props.generation.canRetry ? (
              <Button type="button" variant="secondary" onClick={props.onRetry}>
                <RotateCcw className="size-4" />使用同一请求重试
              </Button>
            ) : null}
          </div>
        ) : null}

        {props.generation.status === 'completed' ? (
          <p className="mb-3 text-xs text-emerald-200">
            已由 {props.generation.provider} / {props.generation.model} 完成 · 第 {props.generation.attempts} 次尝试
          </p>
        ) : null}

        <form onSubmit={props.onSend} className="grid gap-3">
          <Field label="发送消息" hint="最多 8000 字符；首次发送时自动创建 Web 沙盒会话。">
            <Textarea value={props.draft} onChange={(event) => props.onDraftChange(event.target.value)} disabled={submitting} placeholder="测试 Bot 的人设、说话风格和已启用技能…" />
          </Field>
          <Button className="justify-self-end" disabled={submitting || props.result.status === 'loading' || !props.draft.trim()}>
            <Send className="size-4" />{submitting ? '模型生成中…' : '发送到沙盒'}
          </Button>
        </form>
      </div> : <p className="border-t border-white/[0.07] p-5 text-sm text-slate-400">这里仅查看已保存的 QQ 对话。选择 Web 沙盒后可以试聊。</p>}
    </Card>
  )
}

function MessageBubble({ message }: { message: ChatMessage }) {
  const isUser = message.role === 'user'
  return (
    <div className={`flex gap-3 ${isUser ? 'justify-end' : ''}`}>
      <span className={`grid size-8 shrink-0 place-items-center rounded-full ${isUser ? 'order-2 bg-teal-300/10 text-teal-200' : 'bg-indigo-400/10 text-indigo-200'}`}>
        {isUser ? <User className="size-4" /> : <Bot className="size-4" />}
      </span>
      <div className={`max-w-[76%] rounded-2xl px-4 py-3 ${isUser ? 'bg-teal-300/10' : 'bg-white/[0.05]'}`}>
        <p className="whitespace-pre-wrap text-sm leading-6 text-slate-200">{message.content}</p>
        <p className="mt-2 text-[11px] text-slate-600">{formatDate(message.createdAt)}</p>
      </div>
    </div>
  )
}
