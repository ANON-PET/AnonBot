package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}

final case class BotName private (value: String)

object BotName:
  def fromString(raw: String): Either[String, BotName] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 80 then
      Left("Bot name must contain 1 to 80 characters")
    else Right(BotName(normalized))

  given Encoder[BotName] = Encoder.encodeString.contramap(_.value)
  given Decoder[BotName] = Decoder.decodeString.emap(fromString)
