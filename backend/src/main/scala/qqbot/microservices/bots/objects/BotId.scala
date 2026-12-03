package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}

final case class BotId private (value: Long)

object BotId:
  def fromLong(value: Long): Either[String, BotId] =
    if value > 0 then Right(BotId(value))
    else Left("Bot ID must be positive")

  given Encoder[BotId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[BotId] = Decoder.decodeLong.emap(fromLong)
