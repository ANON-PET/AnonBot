package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchDescription private (value: String)

object ResearchDescription:
  def fromString(raw: String): Either[String, ResearchDescription] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 2000 then
      Left("Research description must contain 1 to 2000 characters")
    else Right(ResearchDescription(normalized))

  given Encoder[ResearchDescription] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchDescription] = Decoder.decodeString.emap(fromString)
