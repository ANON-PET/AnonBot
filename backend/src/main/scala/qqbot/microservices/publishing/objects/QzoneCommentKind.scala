package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

enum QzoneCommentKind:
  case OwnReply, AllowedComment, AllowedReply

object QzoneCommentKind:
  def toString(value: QzoneCommentKind): String = value match
    case QzoneCommentKind.OwnReply => "own_reply"
    case QzoneCommentKind.AllowedComment => "allowed_comment"
    case QzoneCommentKind.AllowedReply => "allowed_reply"
  def fromString(raw: String): Either[String, QzoneCommentKind] = raw match
    case "own_reply" => Right(QzoneCommentKind.OwnReply)
    case "allowed_comment" => Right(QzoneCommentKind.AllowedComment)
    case "allowed_reply" => Right(QzoneCommentKind.AllowedReply)
    case _ => Left("Unknown QQ space comment kind")
  given Encoder[QzoneCommentKind] = Encoder.encodeString.contramap(toString)
  given Decoder[QzoneCommentKind] = Decoder.decodeString.emap(fromString)
