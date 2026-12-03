package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}

enum QzoneVisibility:
  case Everyone, Friends, OnlyMe

object QzoneVisibility:
  def toString(visibility: QzoneVisibility): String = visibility match
    case QzoneVisibility.Everyone => "everyone"
    case QzoneVisibility.Friends  => "friends"
    case QzoneVisibility.OnlyMe   => "only_me"

  def fromString(raw: String): Either[String, QzoneVisibility] =
    raw match
      case "everyone" => Right(QzoneVisibility.Everyone)
      case "friends"  => Right(QzoneVisibility.Friends)
      case "only_me" => Right(QzoneVisibility.OnlyMe)
      case _          => Left("Unknown QQ space visibility")

  def snowLumaValue(visibility: QzoneVisibility): Int = visibility match
    case QzoneVisibility.Everyone => 1
    case QzoneVisibility.Friends  => 4
    case QzoneVisibility.OnlyMe   => 64

  given Encoder[QzoneVisibility] = Encoder.encodeString.contramap(toString)
  given Decoder[QzoneVisibility] = Decoder.decodeString.emap(fromString)
