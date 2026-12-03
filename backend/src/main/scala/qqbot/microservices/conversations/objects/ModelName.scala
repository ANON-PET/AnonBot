package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class ModelName private (value: String)

object ModelName:
  def fromString(raw: String): Either[String, ModelName] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 120 then
      Left("Model name must contain 1 to 120 characters")
    else Right(ModelName(normalized))

  given Encoder[ModelName] = Encoder.encodeString.contramap(_.value)
  given Decoder[ModelName] = Decoder.decodeString.emap(fromString)
