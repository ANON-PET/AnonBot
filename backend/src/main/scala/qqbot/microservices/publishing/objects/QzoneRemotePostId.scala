package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

final case class QzoneRemotePostId private (value: String)

object QzoneRemotePostId:
  def fromString(raw: String): Either[String, QzoneRemotePostId] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 128 then
      Left("QQ space remote post ID is invalid")
    else Right(QzoneRemotePostId(normalized))

  given Encoder[QzoneRemotePostId] = Encoder.encodeString.contramap(_.value)
  given Decoder[QzoneRemotePostId] = Decoder.decodeString.emap(fromString)
