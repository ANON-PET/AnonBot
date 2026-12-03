package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

final case class QzoneCommentDraftId private (value: Long)
object QzoneCommentDraftId:
  def fromLong(value: Long): Either[String, QzoneCommentDraftId] =
    if value > 0 then Right(QzoneCommentDraftId(value)) else Left("Comment draft ID must be positive")
  given Encoder[QzoneCommentDraftId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[QzoneCommentDraftId] = Decoder.decodeLong.emap(fromLong)
