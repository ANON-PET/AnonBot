package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchItemId private (value: Long)

object ResearchItemId:
  def fromLong(value: Long): Either[String, ResearchItemId] =
    if value > 0 then Right(ResearchItemId(value))
    else Left("Research item ID must be positive")

  given Encoder[ResearchItemId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[ResearchItemId] = Decoder.decodeLong.emap(fromLong)
