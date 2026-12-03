package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

final case class QzoneRemoteCommentId private (value: String)
object QzoneRemoteCommentId:
  def fromString(raw: String): Either[String, QzoneRemoteCommentId] =
    val value = raw.trim
    if value.nonEmpty && value.length <= 100 then Right(QzoneRemoteCommentId(value))
    else Left("QQ space comment ID is invalid")
  given Encoder[QzoneRemoteCommentId] = Encoder.encodeString.contramap(_.value)
  given Decoder[QzoneRemoteCommentId] = Decoder.decodeString.emap(fromString)
