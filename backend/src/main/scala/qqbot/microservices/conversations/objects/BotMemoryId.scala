package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class BotMemoryId private (value: Long)

object BotMemoryId:
  def fromLong(value: Long): Either[String, BotMemoryId] =
    if value > 0 then Right(BotMemoryId(value))
    else Left("Bot memory ID must be positive")

  given Encoder[BotMemoryId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[BotMemoryId] = Decoder.decodeLong.emap(fromLong)
