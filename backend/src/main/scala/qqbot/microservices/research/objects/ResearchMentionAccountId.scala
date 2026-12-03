package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchMentionAccountId private (value: String)
object ResearchMentionAccountId:
  def fromString(raw: String): Either[String, ResearchMentionAccountId] =
    val value = raw.trim
    if value.matches("[A-Za-z0-9_-]{1,64}") then Right(ResearchMentionAccountId(value))
    else Left("Public mention account ID must contain 1 to 64 letters, numbers, _ or -")
  given Encoder[ResearchMentionAccountId] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchMentionAccountId] = Decoder.decodeString.emap(fromString)
