package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class MessageGenerationId private (value: Long)

object MessageGenerationId:
  def fromLong(value: Long): Either[String, MessageGenerationId] =
    if value > 0 then Right(MessageGenerationId(value))
    else Left("Message generation ID must be positive")

  given Encoder[MessageGenerationId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[MessageGenerationId] = Decoder.decodeLong.emap(fromLong)
