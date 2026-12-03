package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId
import qqbot.shared.model.Timestamp

final case class BotMemory(
  id: BotMemoryId,
  botId: BotId,
  sourceConversationId: Option[ConversationId],
  source: MemorySource,
  scope: MemoryScope,
  visibility: MemoryVisibility,
  content: MemoryContent,
  coveredThroughMessageId: Option[MessageId],
  createdAt: Timestamp
)

object BotMemory:
  given Encoder[BotMemory] = deriveEncoder[BotMemory]
  given Decoder[BotMemory] = deriveDecoder[BotMemory]
