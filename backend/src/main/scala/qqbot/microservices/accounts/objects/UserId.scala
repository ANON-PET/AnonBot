package qqbot.microservices.accounts.objects

import io.circe.{Decoder, Encoder}

final case class UserId private (value: Long)

object UserId:
  def fromLong(value: Long): Either[String, UserId] =
    if value > 0 then Right(UserId(value))
    else Left("User ID must be positive")

  given Encoder[UserId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[UserId] = Decoder.decodeLong.emap(fromLong)
