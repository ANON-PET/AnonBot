package qqbot.microservices.conversations.objects.model

import qqbot.microservices.conversations.objects.MessageContent

final case class ModelMessage(
  role: ModelMessageRole,
  content: MessageContent
)
