package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.shared.model.Timestamp

final case class MessageGeneration(
  id: MessageGenerationId,
  conversationId: ConversationId,
  userMessageId: MessageId,
  assistantMessageId: Option[MessageId],
  clientRequestId: ClientRequestId,
  status: MessageGenerationStatus,
  provider: Option[ModelProviderName],
  model: Option[ModelName],
  failureCode: Option[GenerationFailureCode],
  failureMessage: Option[GenerationFailureMessage],
  failureRetryable: Boolean,
  attempts: GenerationAttemptCount,
  createdAt: Timestamp,
  updatedAt: Timestamp
):
  def canRetry: Boolean =
    status == MessageGenerationStatus.Failed &&
      failureRetryable &&
      attempts.value < GenerationAttemptCount.maximum.value

object MessageGeneration:
  given Encoder[MessageGeneration] = deriveEncoder[MessageGeneration]
  given Decoder[MessageGeneration] = deriveDecoder[MessageGeneration]
