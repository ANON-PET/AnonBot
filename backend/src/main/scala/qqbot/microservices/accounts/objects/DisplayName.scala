package qqbot.microservices.accounts.objects

import io.circe.{Decoder, Encoder}

final case class DisplayName private (value: String)

object DisplayName:
  def fromString(raw: String): Either[String, DisplayName] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 80 then
      Left("Display name must contain 1 to 80 characters")
    else Right(DisplayName(normalized))

  given Encoder[DisplayName] = Encoder.encodeString.contramap(_.value)
  given Decoder[DisplayName] = Decoder.decodeString.emap(fromString)
