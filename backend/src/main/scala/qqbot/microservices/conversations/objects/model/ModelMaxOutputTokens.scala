package qqbot.microservices.conversations.objects.model

final case class ModelMaxOutputTokens private (value: Int)

object ModelMaxOutputTokens:
  val sandboxDefault: ModelMaxOutputTokens = ModelMaxOutputTokens(1024)
  val contextSummary: ModelMaxOutputTokens = ModelMaxOutputTokens(768)
  val personaDraft: ModelMaxOutputTokens = ModelMaxOutputTokens(1200)

  def fromInt(value: Int): Either[String, ModelMaxOutputTokens] =
    if value >= 1 && value <= 8192 then Right(ModelMaxOutputTokens(value))
    else Left("Model max output tokens must be between 1 and 8192")
