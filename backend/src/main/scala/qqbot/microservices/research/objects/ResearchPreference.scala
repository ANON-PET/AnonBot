package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchPreference private (value: String)

object ResearchPreference:
  def fromString(raw: String): Either[String, ResearchPreference] =
    val normalized = raw.trim
    if normalized.length > 200 then Left("Research preference must be at most 200 characters")
    else Right(ResearchPreference(normalized))

  given Encoder[ResearchPreference] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchPreference] = Decoder.decodeString.emap(fromString)
