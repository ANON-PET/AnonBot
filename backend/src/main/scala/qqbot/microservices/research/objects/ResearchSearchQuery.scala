package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchSearchQuery private (value: String)

object ResearchSearchQuery:
  def fromString(raw: String): Either[String, ResearchSearchQuery] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 100 then
      Left("Research search query must contain 1 to 100 characters")
    else Right(ResearchSearchQuery(normalized))

  given Encoder[ResearchSearchQuery] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchSearchQuery] = Decoder.decodeString.emap(fromString)
