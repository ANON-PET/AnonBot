package qqbot.microservices.accounts.objects

import io.circe.{Decoder, Encoder}

final case class SessionId private (value: Long)

object SessionId:
  def fromLong(value: Long): Either[String, SessionId] =
    if value > 0 then Right(SessionId(value))
    else Left("Session ID must be positive")

  given Encoder[SessionId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[SessionId] = Decoder.decodeLong.emap(fromLong)
