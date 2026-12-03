package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchAuthorName private (value: String)

object ResearchAuthorName:
  def fromString(raw: String): Either[String, ResearchAuthorName] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 200 then
      Left("Research author name must contain 1 to 200 characters")
    else Right(ResearchAuthorName(normalized))

  given Encoder[ResearchAuthorName] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchAuthorName] = Decoder.decodeString.emap(fromString)
