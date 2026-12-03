import { useEffect, useRef, useState, type FormEvent } from 'react'
import { ListBotConversationsMessage } from '@/apis/conversations/ListBotConversationsMessage'
import { ListConversationMessagesMessage } from '@/apis/conversations/ListConversationMessagesMessage'
import { SendSandboxMessageMessage } from '@/apis/conversations/SendSandboxMessageMessage'
import { SummarizeSandboxMemoryMessage } from '@/apis/conversations/SummarizeSandboxMemoryMessage'
import type { MutationState } from '@/shared/types/MutationState'
import type {
  ChatMessage,
  ClientRequestId,
  Conversation,
  ModelProviderName,
  SendSandboxMessageResponse,
} from '@/apis/conversations/objects'
import { mergeMessages } from '@/pages/sandbox/functions/mergeMessages'
import { useBotRouteId } from '@/shared/hooks/useBotRouteId'

export type ConversationResult =
  | { status: 'idle' }
  | { status: 'loading' }
  | { status: 'ready'; messages: ChatMessage[] }
  | { status: 'error'; message: string }

export type GenerationViewState =
  | { status: 'idle' }
  | { status: 'submitting' }
  | { status: 'completed'; provider: ModelProviderName; model: string; attempts: number }
  | { status: 'failed'; message: string; canRetry: boolean; attempts: number }

interface PendingMessage {
  clientRequestId: ClientRequestId
  content: string
}

export function useSandboxPage() {
  const botId = useBotRouteId()
  const [conversationId, setConversationId] = useState<number | null>(null)
  const [sandboxConversationId, setSandboxConversationId] = useState<number | null>(null)
  const [conversations, setConversations] = useState<Conversation[]>([])
  const [messages, setMessages] = useState<ChatMessage[]>([])
  const [conversationResult, setConversationResult] = useState<ConversationResult>({ status: 'idle' })
  const [draft, setDraft] = useState('')
  const [generation, setGeneration] = useState<GenerationViewState>({ status: 'idle' })
  const [pendingMessage, setPendingMessage] = useState<PendingMessage | null>(null)
  const [summaryState, setSummaryState] = useState<MutationState>({ status: 'idle' })
  const loadRevision = useRef(0)

  async function load(): Promise<void> {
    if (botId === null) return
    const revision = ++loadRevision.current
    setConversationResult({ status: 'loading' })
    try {
      const listed = await new ListBotConversationsMessage(botId).send()
      const sandboxId = listed.conversations.find((conversation) => conversation.channel === 'web_sandbox')?.id ?? null
      const selected = listed.conversations.find((conversation) => conversation.id === conversationId)
      const targetId = selected?.id ?? sandboxId
      const response = targetId === null
        ? { messages: [] }
        : await new ListConversationMessagesMessage(targetId).send()
      if (revision !== loadRevision.current) return
      setConversations(listed.conversations)
      setSandboxConversationId(sandboxId)
      setConversationId(targetId)
      setMessages(response.messages)
      setConversationResult({ status: 'ready', messages: response.messages })
    } catch (problem) {
      if (revision !== loadRevision.current) return
      setConversationResult({
        status: 'error',
        message: problem instanceof Error ? problem.message : '读取失败',
      })
    }
  }

  useEffect(() => {
    setConversationId(null)
    setSandboxConversationId(null)
    setConversations([])
    setMessages([])
    setGeneration({ status: 'idle' })
    setPendingMessage(null)
    void load()
    return () => { loadRevision.current += 1 }
  }, [botId])

  async function selectConversation(selectedId: number | null): Promise<void> {
    const targetId = selectedId === null ? sandboxConversationId : selectedId
    if (targetId !== null && targetId !== sandboxConversationId && !conversations.some((conversation) => conversation.id === targetId)) return
    const revision = ++loadRevision.current
    setConversationResult({ status: 'loading' })
    try {
      const response = targetId === null ? { messages: [] } : await new ListConversationMessagesMessage(targetId).send()
      if (revision !== loadRevision.current) return
      setConversationId(targetId)
      setMessages(response.messages)
      setConversationResult({ status: 'ready', messages: response.messages })
    } catch (problem) {
      if (revision !== loadRevision.current) return
      setConversationResult({ status: 'error', message: problem instanceof Error ? problem.message : '读取失败' })
    }
  }

  async function send(event: FormEvent<HTMLFormElement>): Promise<void> {
    event.preventDefault()
    if (generation.status === 'submitting' || conversationResult.status === 'loading' || botId === null || conversationId !== sandboxConversationId) return

    const normalized = draft.trim()
    if (!normalized || normalized.length > 8000) {
      setGeneration({
        status: 'failed',
        message: '消息需要包含 1–8000 个字符',
        canRetry: false,
        attempts: 0,
      })
      return
    }

    const request: PendingMessage = {
      clientRequestId: crypto.randomUUID() as ClientRequestId,
      content: normalized,
    }
    setPendingMessage(request)
    setDraft('')
    await executeSend(request)
  }

  async function retry(): Promise<void> {
    if (generation.status === 'submitting' || !pendingMessage) return
    await executeSend(pendingMessage)
  }

  async function executeSend(request: PendingMessage): Promise<void> {
    if (botId === null) return
    setGeneration({ status: 'submitting' })
    try {
      const response = await new SendSandboxMessageMessage(
        botId,
        request.clientRequestId,
        request.content,
      ).send()
      applyResponse(response)
    } catch (problem) {
      setGeneration({
        status: 'failed',
        message: problem instanceof Error ? problem.message : '发送失败',
        canRetry: true,
        attempts: 0,
      })
    }
  }

  function applyResponse(response: SendSandboxMessageResponse): void {
    setConversationId(response.conversationId)
    setSandboxConversationId(response.conversationId)
    setMessages((current) =>
      mergeMessages(current, [response.userMessage, response.assistantMessage])
    )
    if (
      response.generation.status === 'completed'
      && response.generation.provider
      && response.generation.model
    ) {
      setPendingMessage(null)
      setGeneration({
        status: 'completed',
        provider: response.generation.provider,
        model: response.generation.model,
        attempts: response.generation.attempts,
      })
    } else {
      setGeneration({
        status: 'failed',
        message: response.generation.failureMessage ?? '模型没有生成回复',
        canRetry: response.canRetry,
        attempts: response.generation.attempts,
      })
    }
  }

  async function summarize(): Promise<void> {
    if (botId === null || summaryState.status === 'submitting') return
    setSummaryState({ status: 'submitting' })
    try {
      const response = await new SummarizeSandboxMemoryMessage(botId).send()
      setSummaryState({
        status: 'success',
        message: response.memory
          ? '本轮尚未整理的消息已保存为长期记忆。'
          : '没有新的消息需要整理。',
      })
    } catch (problem) {
      setSummaryState({ status: 'error', message: problem instanceof Error ? problem.message : '整理记忆失败' })
    }
  }

  return {
    botId,
    conversation: {
      id: conversationId,
      sandboxId: sandboxConversationId,
      conversations,
      messages,
      result: conversationResult,
    },
    composer: { draft, generation },
    summaryState,
    actions: {
      setDraft,
      load,
      selectConversation,
      send,
      retry,
      summarize,
    },
  }
}
