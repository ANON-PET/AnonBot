package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.deployments.objects.DeploymentId
import qqbot.shared.model.Timestamp

final case class Conversation(
  id: ConversationId,
  botId: BotId,
  deploymentId: Option[DeploymentId],
  externalChatId: Option[ExternalChatId],
  channel: ConversationChannel,
  title: ConversationTitle,
  createdAt: Timestamp,
  lastMessageAt: Timestamp
)

object Conversation:
  given Encoder[Conversation] = deriveEncoder[Conversation]
  given Decoder[Conversation] = deriveDecoder[Conversation]
