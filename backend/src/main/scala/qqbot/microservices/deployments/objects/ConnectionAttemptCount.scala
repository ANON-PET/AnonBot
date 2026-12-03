package qqbot.microservices.deployments.objects

import io.circe.{Decoder, Encoder}

final case class ConnectionAttemptCount private (value: Int) extends AnyVal

object ConnectionAttemptCount:
  val zero: ConnectionAttemptCount = ConnectionAttemptCount(0)

  def fromInt(value: Int): Either[String, ConnectionAttemptCount] =
    if value >= 0 then Right(ConnectionAttemptCount(value))
    else Left("Connection attempt count must not be negative")

  given Encoder[ConnectionAttemptCount] = Encoder.encodeInt.contramap(_.value)
  given Decoder[ConnectionAttemptCount] =
    Decoder.decodeInt.emap(fromInt)
