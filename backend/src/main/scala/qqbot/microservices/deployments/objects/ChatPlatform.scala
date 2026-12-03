package qqbot.microservices.deployments.objects

import io.circe.{Decoder, Encoder}

enum ChatPlatform:
  case QQOfficialBot
  case OneBotV11
  case WebSandbox

object ChatPlatform:
  def toString(platform: ChatPlatform): String =
    platform match
      case ChatPlatform.QQOfficialBot => "qq_official_bot"
      case ChatPlatform.OneBotV11     => "onebot_v11"
      case ChatPlatform.WebSandbox    => "web_sandbox"

  def fromString(value: String): Either[String, ChatPlatform] =
    value.trim.toLowerCase match
      case "qq_official_bot" => Right(ChatPlatform.QQOfficialBot)
      case "onebot_v11"      => Right(ChatPlatform.OneBotV11)
      case "web_sandbox"     => Right(ChatPlatform.WebSandbox)
      case other             => Left(s"Unsupported ChatPlatform value: $other")

  given Encoder[ChatPlatform] = Encoder.encodeString.contramap(toString)
  given Decoder[ChatPlatform] = Decoder.decodeString.emap(fromString)
