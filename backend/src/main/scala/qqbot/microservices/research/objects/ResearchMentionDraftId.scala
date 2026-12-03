package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchMentionDraftId private (value: Long)
object ResearchMentionDraftId:
  def fromLong(value: Long): Either[String, ResearchMentionDraftId] =
    if value > 0 then Right(ResearchMentionDraftId(value)) else Left("Mention draft ID must be positive")
  given Encoder[ResearchMentionDraftId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[ResearchMentionDraftId] = Decoder.decodeLong.emap(fromLong)
