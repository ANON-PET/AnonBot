package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

enum QzonePostStatus:
  case Draft, Approved, Sending, Published, Failed

object QzonePostStatus:
  def toString(status: QzonePostStatus): String = status match
    case QzonePostStatus.Draft     => "draft"
    case QzonePostStatus.Approved  => "approved"
    case QzonePostStatus.Sending   => "sending"
    case QzonePostStatus.Published => "published"
    case QzonePostStatus.Failed    => "failed"

  def fromString(raw: String): Either[String, QzonePostStatus] =
    raw match
      case "draft"     => Right(QzonePostStatus.Draft)
      case "approved"  => Right(QzonePostStatus.Approved)
      case "sending"   => Right(QzonePostStatus.Sending)
      case "published" => Right(QzonePostStatus.Published)
      case "failed"    => Right(QzonePostStatus.Failed)
      case _           => Left("Unknown QQ space post status")

  given Encoder[QzonePostStatus] = Encoder.encodeString.contramap(toString)
  given Decoder[QzonePostStatus] = Decoder.decodeString.emap(fromString)
