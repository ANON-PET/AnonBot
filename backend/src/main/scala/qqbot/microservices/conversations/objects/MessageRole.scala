package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

enum MessageRole:
  case User
  case Bot
  case System

object MessageRole:
  def toString(role: MessageRole): String =
    role match
      case MessageRole.User   => "user"
      case MessageRole.Bot    => "bot"
      case MessageRole.System => "system"

  def fromString(value: String): Either[String, MessageRole] =
    value.trim.toLowerCase match
      case "user"   => Right(MessageRole.User)
      case "bot"    => Right(MessageRole.Bot)
      case "system" => Right(MessageRole.System)
      case other    => Left(s"Unsupported MessageRole value: $other")

  given Encoder[MessageRole] = Encoder.encodeString.contramap(toString)
  given Decoder[MessageRole] = Decoder.decodeString.emap(fromString)
