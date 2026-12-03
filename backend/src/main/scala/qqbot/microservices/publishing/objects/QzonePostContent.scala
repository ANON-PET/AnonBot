package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

final case class QzonePostContent private (value: String)

object QzonePostContent:
  def fromString(raw: String): Either[String, QzonePostContent] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 2000 then
      Left("QQ space post content must contain 1 to 2000 characters")
    else Right(QzonePostContent(normalized))

  given Encoder[QzonePostContent] = Encoder.encodeString.contramap(_.value)
  given Decoder[QzonePostContent] = Decoder.decodeString.emap(fromString)
