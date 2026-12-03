package qqbot.microservices.conversations.objects.model

import qqbot.microservices.conversations.objects.{MessageContent, ModelName, ModelProviderName}

final case class ModelResponse(
  content: MessageContent,
  provider: ModelProviderName,
  model: ModelName
)
