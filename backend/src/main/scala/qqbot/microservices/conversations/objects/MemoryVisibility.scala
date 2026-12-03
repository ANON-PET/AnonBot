package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

enum MemoryVisibility:
  case OwnerAndModel
  case OwnerOnly

object MemoryVisibility:
  def toString(value: MemoryVisibility): String = value match
    case MemoryVisibility.OwnerAndModel => "owner_and_model"
    case MemoryVisibility.OwnerOnly     => "owner_only"

  def fromString(raw: String): Either[String, MemoryVisibility] =
    raw.trim.toLowerCase match
      case "owner_and_model" => Right(MemoryVisibility.OwnerAndModel)
      case "owner_only"     => Right(MemoryVisibility.OwnerOnly)
      case other => Left(s"Unsupported MemoryVisibility value: $other")

  given Encoder[MemoryVisibility] = Encoder.encodeString.contramap(toString)
  given Decoder[MemoryVisibility] = Decoder.decodeString.emap(fromString)
