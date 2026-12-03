package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchRemoteCommentId private (value: String)
object ResearchRemoteCommentId:
  def fromString(raw: String): Either[String, ResearchRemoteCommentId] =
    val value = raw.trim
    if value.nonEmpty && value.length <= 100 then Right(ResearchRemoteCommentId(value))
    else Left("Remote comment ID is invalid")
  given Encoder[ResearchRemoteCommentId] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchRemoteCommentId] = Decoder.decodeString.emap(fromString)
