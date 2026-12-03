package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class MemoryContent private (value: String)

object MemoryContent:
  def fromString(raw: String): Either[String, MemoryContent] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 2000 then
      Left("Memory content must contain 1 to 2000 characters")
    else Right(MemoryContent(normalized))

  given Encoder[MemoryContent] = Encoder.encodeString.contramap(_.value)
  given Decoder[MemoryContent] = Decoder.decodeString.emap(fromString)
