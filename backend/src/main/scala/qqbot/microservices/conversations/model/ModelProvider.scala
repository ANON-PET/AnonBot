package qqbot.microservices.conversations.model

import cats.effect.IO
import qqbot.microservices.conversations.objects.{ModelName, ModelProviderName}
import qqbot.microservices.conversations.objects.model.{ModelRequest, ModelResponse}

trait ModelProvider:
  def providerName: ModelProviderName
  def modelName: ModelName
  def generate(request: ModelRequest): IO[ModelResponse]
