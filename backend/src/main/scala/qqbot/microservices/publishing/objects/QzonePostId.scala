package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

final case class QzonePostId private (value: Long)

object QzonePostId:
  def fromLong(value: Long): Either[String, QzonePostId] =
    if value > 0 then Right(QzonePostId(value))
    else Left("QQ space post ID must be positive")

  given Encoder[QzonePostId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[QzonePostId] = Decoder.decodeLong.emap(fromLong)
