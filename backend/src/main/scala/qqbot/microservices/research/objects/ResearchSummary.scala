package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchSummary private (value: String)

object ResearchSummary:
  def fromString(raw: String): Either[String, ResearchSummary] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 4000 then
      Left("Research summary must contain 1 to 4000 characters")
    else Right(ResearchSummary(normalized))

  given Encoder[ResearchSummary] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchSummary] = Decoder.decodeString.emap(fromString)
