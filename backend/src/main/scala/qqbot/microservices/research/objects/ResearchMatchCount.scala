package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchMatchCount private (value: Int)

object ResearchMatchCount:
  def fromInt(value: Int): Either[String, ResearchMatchCount] =
    if value >= 1 && value <= 100 then Right(ResearchMatchCount(value))
    else Left("ResearchMatchCount must be between 1 and 100")

  given Encoder[ResearchMatchCount] = Encoder.encodeInt.contramap(_.value)
  given Decoder[ResearchMatchCount] = Decoder.decodeInt.emap(fromInt)
