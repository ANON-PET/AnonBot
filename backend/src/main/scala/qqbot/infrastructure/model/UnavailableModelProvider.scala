package qqbot.infrastructure.model

import cats.effect.IO
import qqbot.microservices.conversations.model.ModelProvider
import qqbot.microservices.conversations.objects.{
  GenerationFailureCode,
  ModelName,
  ModelProviderName
}
import qqbot.microservices.conversations.objects.model.{ModelRequest, ModelResponse}

final class UnavailableModelProvider(
  override val providerName: ModelProviderName,
  override val modelName: ModelName,
  reason: String
) extends ModelProvider:
  override def generate(_request: ModelRequest): IO[ModelResponse] =
    IO.raiseError(
      ModelHttpClient.failure(
        providerName,
        modelName,
        GenerationFailureCode.ProviderUnavailable,
        reason,
        retryable = false
      )
    )
