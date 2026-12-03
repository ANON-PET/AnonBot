package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

enum MemorySource:
  case ConversationSummary

object MemorySource:
  def toString(value: MemorySource): String = value match
    case MemorySource.ConversationSummary => "conversation_summary"

  def fromString(raw: String): Either[String, MemorySource] =
    raw.trim.toLowerCase match
      case "conversation_summary" => Right(MemorySource.ConversationSummary)
      case other => Left(s"Unsupported MemorySource value: $other")

  given Encoder[MemorySource] = Encoder.encodeString.contramap(toString)
  given Decoder[MemorySource] = Decoder.decodeString.emap(fromString)
