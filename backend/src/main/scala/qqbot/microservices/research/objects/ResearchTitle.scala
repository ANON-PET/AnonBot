package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchTitle private (value: String)

object ResearchTitle:
  def fromString(raw: String): Either[String, ResearchTitle] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 200 then
      Left("Research title must contain 1 to 200 characters")
    else Right(ResearchTitle(normalized))

  given Encoder[ResearchTitle] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchTitle] = Decoder.decodeString.emap(fromString)
