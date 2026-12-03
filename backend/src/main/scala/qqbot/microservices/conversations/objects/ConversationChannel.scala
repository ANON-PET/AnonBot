package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

enum ConversationChannel:
  case WebSandbox
  case QQGroup
  case QQPrivate

object ConversationChannel:
  def toString(channel: ConversationChannel): String =
    channel match
      case ConversationChannel.WebSandbox => "web_sandbox"
      case ConversationChannel.QQGroup     => "qq_group"
      case ConversationChannel.QQPrivate   => "qq_private"

  def fromString(value: String): Either[String, ConversationChannel] =
    value.trim.toLowerCase match
      case "web_sandbox" => Right(ConversationChannel.WebSandbox)
      case "qq_group"    => Right(ConversationChannel.QQGroup)
      case "qq_private"  => Right(ConversationChannel.QQPrivate)
      case other         => Left(s"Unsupported ConversationChannel value: $other")

  given Encoder[ConversationChannel] = Encoder.encodeString.contramap(toString)
  given Decoder[ConversationChannel] = Decoder.decodeString.emap(fromString)
