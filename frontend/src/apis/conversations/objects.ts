export type MessageRole = 'user' | 'bot' | 'system'

export interface ChatMessage {
  id: number
  conversationId: number
  role: MessageRole
  content: string
  createdAt: string
}

export type ConversationChannel = 'web_sandbox' | 'qq_private' | 'qq_group'

export interface Conversation {
  id: number
  botId: number
  deploymentId: number | null
  externalChatId: string | null
  channel: ConversationChannel
  title: string
  createdAt: string
  lastMessageAt: string
}

export interface ListBotConversationsResponse { conversations: Conversation[] }

export type ClientRequestId = string

export type MessageGenerationStatus = 'pending' | 'generating' | 'completed' | 'failed'

export type ModelProviderName = 'deepseek' | 'ollama'

export type GenerationFailureCode =
  | 'provider_unavailable'
  | 'timeout'
  | 'rate_limited'
  | 'invalid_api_key'
  | 'insufficient_balance'
  | 'request_rejected'
  | 'invalid_response'

export interface MessageGeneration {
  id: number
  conversationId: number
  userMessageId: number
  assistantMessageId: number | null
  clientRequestId: ClientRequestId
  status: MessageGenerationStatus
  provider: ModelProviderName | null
  model: string | null
  failureCode: GenerationFailureCode | null
  failureMessage: string | null
  failureRetryable: boolean
  attempts: number
  createdAt: string
  updatedAt: string
}

export interface SendSandboxMessageResponse {
  conversationId: number
  userMessage: ChatMessage
  assistantMessage: ChatMessage | null
  generation: MessageGeneration
  canRetry: boolean
}

export interface ListConversationMessagesResponse { messages: ChatMessage[] }

export interface GetBotStatisticsResponse {
  botId: number
  totalConversations: number
  totalMessages: number
  activeDeployments: number
  lastActiveAt: string | null
}

export type MemorySource = 'conversation_summary'
export type MemoryScope = 'bot'
export type MemoryVisibility = 'owner_and_model' | 'owner_only'

export interface BotMemory {
  id: number
  botId: number
  sourceConversationId: number | null
  source: MemorySource
  scope: MemoryScope
  visibility: MemoryVisibility
  content: string
  coveredThroughMessageId: number | null
  createdAt: string
}

export interface ListBotMemoriesResponse { memories: BotMemory[] }
export interface DeleteBotMemoryResponse { deletedMemoryId: number }
export interface SummarizeSandboxMemoryResponse { memory: BotMemory | null }
