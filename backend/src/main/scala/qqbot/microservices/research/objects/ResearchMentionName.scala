package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchMentionName private (value: String)
object ResearchMentionName:
  def fromString(raw: String): Either[String, ResearchMentionName] =
    val value = raw.trim
    if value.nonEmpty && value.length <= 80 && !value.contains('@') && !value.contains('\n') then
      Right(ResearchMentionName(value))
    else Left("Mention name must contain 1 to 80 characters without @ or newlines")
  given Encoder[ResearchMentionName] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchMentionName] = Decoder.decodeString.emap(fromString)
