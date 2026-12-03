package qqbot.microservices.accounts.objects

import io.circe.{Decoder, Encoder}

final case class UserToken private[accounts] (value: String)

object UserToken:
  def fromString(raw: String): Either[String, UserToken] =
    val normalized = raw.trim
    if normalized.isEmpty then Left("User token cannot be empty")
    else Right(UserToken(normalized))

  given Encoder[UserToken] = Encoder.encodeString.contramap(_.value)
  given Decoder[UserToken] = Decoder.decodeString.emap(fromString)
