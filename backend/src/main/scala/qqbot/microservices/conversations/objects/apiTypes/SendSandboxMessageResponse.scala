package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.conversations.objects.{
  ChatMessage,
  ConversationId,
  MessageGeneration
}

final case class SendSandboxMessageResponse(
  conversationId: ConversationId,
  userMessage: ChatMessage,
  assistantMessage: Option[ChatMessage],
  generation: MessageGeneration,
  canRetry: Boolean
)

object SendSandboxMessageResponse:
  given Encoder[SendSandboxMessageResponse] = deriveEncoder[SendSandboxMessageResponse]
  given Decoder[SendSandboxMessageResponse] = deriveDecoder[SendSandboxMessageResponse]
