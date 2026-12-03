package qqbot.microservices.conversations.objects

final case class ConversationReplyResult(
  userMessage: ChatMessage,
  assistantMessage: Option[ChatMessage],
  generation: MessageGeneration
)
