package qqbot.microservices.conversations.objects.model

import qqbot.microservices.conversations.objects.{
  GenerationFailureCode,
  GenerationFailureMessage,
  ModelName,
  ModelProviderName
}

final case class ModelProviderFailure(
  provider: ModelProviderName,
  model: ModelName,
  code: GenerationFailureCode,
  publicMessage: GenerationFailureMessage,
  retryable: Boolean
) extends RuntimeException(publicMessage.value)
