package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

final case class QzonePostBrief private (value: String)

object QzonePostBrief:
  def fromString(raw: String): Either[String, QzonePostBrief] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 1000 then
      Left("QQ space post brief must contain 1 to 1000 characters")
    else Right(QzonePostBrief(normalized))

  given Encoder[QzonePostBrief] = Encoder.encodeString.contramap(_.value)
  given Decoder[QzonePostBrief] = Decoder.decodeString.emap(fromString)
