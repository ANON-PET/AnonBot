package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class MessageContent private (value: String)
object MessageContent:
  def fromString(raw: String): Either[String, MessageContent] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 8000 then Left("Message content must contain 1 to 8000 characters")
    else Right(MessageContent(normalized))
  given Encoder[MessageContent] = Encoder.encodeString.contramap(_.value)
  given Decoder[MessageContent] = Decoder.decodeString.emap(fromString)
