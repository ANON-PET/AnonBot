package qqbot.microservices.conversations.objects.model

final case class ModelTemperature private (value: Double)

object ModelTemperature:
  val conversational: ModelTemperature = ModelTemperature(0.8)
  val precise: ModelTemperature = ModelTemperature(0.2)

  def fromDouble(value: Double): Either[String, ModelTemperature] =
    if value >= 0.0 && value <= 2.0 then Right(ModelTemperature(value))
    else Left("Model temperature must be between 0 and 2")
