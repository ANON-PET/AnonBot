package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

enum QzoneCommentStatus:
  case Draft, Approved, Sending, Published, Failed

object QzoneCommentStatus:
  def toString(value: QzoneCommentStatus): String = value match
    case QzoneCommentStatus.Draft => "draft"
    case QzoneCommentStatus.Approved => "approved"
    case QzoneCommentStatus.Sending => "sending"
    case QzoneCommentStatus.Published => "published"
    case QzoneCommentStatus.Failed => "failed"
  def fromString(raw: String): Either[String, QzoneCommentStatus] = raw match
    case "draft" => Right(QzoneCommentStatus.Draft)
    case "approved" => Right(QzoneCommentStatus.Approved)
    case "sending" => Right(QzoneCommentStatus.Sending)
    case "published" => Right(QzoneCommentStatus.Published)
    case "failed" => Right(QzoneCommentStatus.Failed)
    case _ => Left("Unknown QQ space comment status")
  given Encoder[QzoneCommentStatus] = Encoder.encodeString.contramap(toString)
  given Decoder[QzoneCommentStatus] = Decoder.decodeString.emap(fromString)
