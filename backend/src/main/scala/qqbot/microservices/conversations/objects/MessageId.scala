package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class MessageId private (value: Long)

object MessageId:
  def fromLong(value: Long): Either[String, MessageId] =
    if value > 0 then Right(MessageId(value))
    else Left("Message ID must be positive")

  given Encoder[MessageId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[MessageId] = Decoder.decodeLong.emap(fromLong)
