package qqbot.infrastructure.model

import io.circe.{Decoder, Encoder}

final case class ModelApiKey private (value: String):
  override def toString: String = "ModelApiKey([redacted])"

object ModelApiKey:
  def fromString(raw: String): Either[String, ModelApiKey] =
    val normalized = raw.trim
    if normalized.length < 10 || normalized.length > 500 then
      Left("Model API key must contain 10 to 500 characters")
    else Right(ModelApiKey(normalized))

  given Encoder[ModelApiKey] = Encoder.encodeString.contramap(_.value)
  given Decoder[ModelApiKey] = Decoder.decodeString.emap(fromString)
