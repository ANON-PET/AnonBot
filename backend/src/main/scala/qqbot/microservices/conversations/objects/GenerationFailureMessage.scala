package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class GenerationFailureMessage private[qqbot] (value: String)

object GenerationFailureMessage:
  def fromString(raw: String): Either[String, GenerationFailureMessage] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 500 then
      Left("Generation failure message must contain 1 to 500 characters")
    else Right(GenerationFailureMessage(normalized))

  given Encoder[GenerationFailureMessage] = Encoder.encodeString.contramap(_.value)
  given Decoder[GenerationFailureMessage] = Decoder.decodeString.emap(fromString)
