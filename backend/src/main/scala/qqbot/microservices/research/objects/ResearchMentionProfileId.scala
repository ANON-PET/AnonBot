package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchMentionProfileId private (value: Long)
object ResearchMentionProfileId:
  def fromLong(value: Long): Either[String, ResearchMentionProfileId] =
    if value > 0 then Right(ResearchMentionProfileId(value)) else Left("Mention profile ID must be positive")
  given Encoder[ResearchMentionProfileId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[ResearchMentionProfileId] = Decoder.decodeLong.emap(fromLong)
