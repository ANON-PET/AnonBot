package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchWatchId private (value: Long)

object ResearchWatchId:
  def fromLong(value: Long): Either[String, ResearchWatchId] =
    if value > 0 then Right(ResearchWatchId(value)) else Left("ResearchWatchId must be positive")

  given Encoder[ResearchWatchId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[ResearchWatchId] = Decoder.decodeLong.emap(fromLong)
