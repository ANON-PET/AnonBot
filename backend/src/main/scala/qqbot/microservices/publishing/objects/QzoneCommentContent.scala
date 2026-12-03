package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

final case class QzoneCommentContent private (value: String)
object QzoneCommentContent:
  def fromString(raw: String): Either[String, QzoneCommentContent] =
    val value = raw.trim
    if value.nonEmpty && value.length <= 1000 then Right(QzoneCommentContent(value))
    else Left("QQ space comment must contain 1 to 1000 characters")
  given Encoder[QzoneCommentContent] = Encoder.encodeString.contramap(_.value)
  given Decoder[QzoneCommentContent] = Decoder.decodeString.emap(fromString)
