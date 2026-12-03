package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

enum MemoryScope:
  case Bot

object MemoryScope:
  def toString(value: MemoryScope): String = value match
    case MemoryScope.Bot => "bot"

  def fromString(raw: String): Either[String, MemoryScope] =
    raw.trim.toLowerCase match
      case "bot" => Right(MemoryScope.Bot)
      case other => Left(s"Unsupported MemoryScope value: $other")

  given Encoder[MemoryScope] = Encoder.encodeString.contramap(toString)
  given Decoder[MemoryScope] = Decoder.decodeString.emap(fromString)
