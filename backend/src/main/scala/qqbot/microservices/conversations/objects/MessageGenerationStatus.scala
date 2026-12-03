package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

enum MessageGenerationStatus:
  case Pending
  case Generating
  case Completed
  case Failed

object MessageGenerationStatus:
  def toString(status: MessageGenerationStatus): String =
    status match
      case MessageGenerationStatus.Pending    => "pending"
      case MessageGenerationStatus.Generating => "generating"
      case MessageGenerationStatus.Completed  => "completed"
      case MessageGenerationStatus.Failed     => "failed"

  def fromString(raw: String): Either[String, MessageGenerationStatus] =
    raw.trim.toLowerCase match
      case "pending"    => Right(MessageGenerationStatus.Pending)
      case "generating" => Right(MessageGenerationStatus.Generating)
      case "completed"  => Right(MessageGenerationStatus.Completed)
      case "failed"     => Right(MessageGenerationStatus.Failed)
      case other => Left(s"Unsupported MessageGenerationStatus value: $other")

  given Encoder[MessageGenerationStatus] = Encoder.encodeString.contramap(toString)
  given Decoder[MessageGenerationStatus] = Decoder.decodeString.emap(fromString)
