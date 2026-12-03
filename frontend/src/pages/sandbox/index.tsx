import { ConversationReader } from '@/pages/sandbox/components/ConversationReader'
import { SandboxBoundary } from '@/pages/sandbox/components/SandboxBoundary'
import { useSandboxPage } from '@/pages/sandbox/hooks/useSandboxPage'
import { PageHeader } from '@/shared/components/PageHeader'
import { ErrorState } from '@/shared/components/PageState'

export default function SandboxPage() {
  const page = useSandboxPage()
  if (page.botId === null) return <ErrorState message="地址中的 Bot ID 不是合法正整数" />

  return (
    <div className="grid gap-8">
      <PageHeader eyebrow="Sandbox" title="Web 对话沙盒" description="使用 Bot 的真实人设、已启用技能与短期上下文生成回复；失败会被明确保存，并可使用同一请求安全重试。" />
      <div className="grid min-w-0 items-start gap-6 xl:grid-cols-[minmax(0,.72fr)_minmax(0,1.28fr)]">
        <SandboxBoundary botId={page.botId} summaryState={page.summaryState} onSummarize={page.actions.summarize} />
        <ConversationReader
          conversationId={page.conversation.id}
          sandboxConversationId={page.conversation.sandboxId}
          conversations={page.conversation.conversations}
          messages={page.conversation.messages}
          result={page.conversation.result}
          draft={page.composer.draft}
          generation={page.composer.generation}
          onDraftChange={page.actions.setDraft}
          onLoad={page.actions.load}
          onSelectConversation={page.actions.selectConversation}
          onSend={page.actions.send}
          onRetry={page.actions.retry}
        />
      </div>
    </div>
  )
}
