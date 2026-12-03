package qqbot.microservices.conversations.objects.model

final case class CompiledSystemPrompt private (value: String)

object CompiledSystemPrompt:
  def fromString(raw: String): Either[String, CompiledSystemPrompt] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 16000 then
      Left("Compiled system prompt must contain 1 to 16000 characters")
    else Right(CompiledSystemPrompt(normalized))
