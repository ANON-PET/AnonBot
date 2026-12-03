package qqbot.microservices.accounts.objects

import io.circe.{Decoder, Encoder}

final case class UserPassword private[accounts] (value: String):
  override def toString: String = "UserPassword([redacted])"

object UserPassword:
  def fromString(raw: String): Either[String, UserPassword] =
    if raw.length < 8 || raw.length > 128 then
      Left("Password must contain 8 to 128 characters")
    else Right(UserPassword(raw))

  given Encoder[UserPassword] = Encoder.encodeString.contramap(_.value)
  given Decoder[UserPassword] = Decoder.decodeString.emap(fromString)
