package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchSourceText private (value: String)

object ResearchSourceText:
  def fromString(raw: String): Either[String, ResearchSourceText] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 6000 then
      Left("Research source text must contain 1 to 6000 characters")
    else Right(ResearchSourceText(normalized))

  given Encoder[ResearchSourceText] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchSourceText] = Decoder.decodeString.emap(fromString)
