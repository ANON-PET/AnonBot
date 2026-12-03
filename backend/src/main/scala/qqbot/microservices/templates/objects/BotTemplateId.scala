package qqbot.microservices.templates.objects

import io.circe.{Decoder, Encoder}

final case class BotTemplateId private (value: Long)

object BotTemplateId:
  def fromLong(value: Long): Either[String, BotTemplateId] =
    if value > 0 then Right(BotTemplateId(value))
    else Left("Bot template ID must be positive")

  given Encoder[BotTemplateId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[BotTemplateId] = Decoder.decodeLong.emap(fromLong)
