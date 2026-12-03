package qqbot.microservices.accounts.objects

import io.circe.{Decoder, Encoder}

final case class Username private (value: String)

object Username:
  def fromString(raw: String): Either[String, Username] =
    val normalized = raw.trim.toLowerCase
    if normalized.length < 3 || normalized.length > 40 then
      Left("Username must contain 3 to 40 characters")
    else if !normalized.matches("[a-z0-9_]+") then
      Left("Username may contain only lowercase letters, digits, and underscores")
    else Right(Username(normalized))

  given Encoder[Username] = Encoder.encodeString.contramap(_.value)
  given Decoder[Username] = Decoder.decodeString.emap(fromString)
