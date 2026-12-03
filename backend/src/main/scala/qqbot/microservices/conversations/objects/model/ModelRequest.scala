package qqbot.microservices.conversations.objects.model

final case class ModelRequest(
  systemPrompt: CompiledSystemPrompt,
  messages: List[ModelMessage],
  temperature: ModelTemperature,
  maxOutputTokens: ModelMaxOutputTokens
)
