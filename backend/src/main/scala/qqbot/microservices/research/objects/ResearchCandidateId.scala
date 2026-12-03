package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchCandidateId private (value: Long)

object ResearchCandidateId:
  def fromLong(value: Long): Either[String, ResearchCandidateId] =
    if value > 0 then Right(ResearchCandidateId(value)) else Left("ResearchCandidateId must be positive")

  given Encoder[ResearchCandidateId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[ResearchCandidateId] = Decoder.decodeLong.emap(fromLong)
