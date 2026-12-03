package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class ExternalChatId private (value: String)

object ExternalChatId:
  def fromString(raw: String): Either[String, ExternalChatId] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 200 then
      Left("External chat ID must contain 1 to 200 characters")
    else Right(ExternalChatId(normalized))

  given Encoder[ExternalChatId] = Encoder.encodeString.contramap(_.value)
  given Decoder[ExternalChatId] = Decoder.decodeString.emap(fromString)
