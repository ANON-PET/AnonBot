package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}

enum BotStatus:
  case Draft
  case Ready
  case Running
  case Stopped
  case Failed

object BotStatus:
  def toString(status: BotStatus): String =
    status match
      case BotStatus.Draft   => "draft"
      case BotStatus.Ready   => "ready"
      case BotStatus.Running => "running"
      case BotStatus.Stopped => "stopped"
      case BotStatus.Failed  => "failed"

  def fromString(value: String): Either[String, BotStatus] =
    value.trim.toLowerCase match
      case "draft"   => Right(BotStatus.Draft)
      case "ready"   => Right(BotStatus.Ready)
      case "running" => Right(BotStatus.Running)
      case "stopped" => Right(BotStatus.Stopped)
      case "failed"  => Right(BotStatus.Failed)
      case other     => Left(s"Unsupported BotStatus value: $other")

  given Encoder[BotStatus] = Encoder.encodeString.contramap(toString)
  given Decoder[BotStatus] = Decoder.decodeString.emap(fromString)
