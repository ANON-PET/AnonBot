package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.shared.model.Timestamp

final case class ChatMessage(
  id: MessageId,
  conversationId: ConversationId,
  role: MessageRole,
  content: MessageContent,
  createdAt: Timestamp
)

object ChatMessage:
  given Encoder[ChatMessage] = deriveEncoder[ChatMessage]
  given Decoder[ChatMessage] = deriveDecoder[ChatMessage]
