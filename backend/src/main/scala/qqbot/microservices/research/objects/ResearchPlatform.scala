package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

enum ResearchPlatform:
  case Bilibili
  case Heybox
  case Douyin

object ResearchPlatform:
  def toString(platform: ResearchPlatform): String =
    platform match
      case ResearchPlatform.Bilibili => "bilibili"
      case ResearchPlatform.Heybox   => "heybox"
      case ResearchPlatform.Douyin   => "douyin"

  def fromString(raw: String): Either[String, ResearchPlatform] =
    raw.trim.toLowerCase match
      case "bilibili" => Right(ResearchPlatform.Bilibili)
      case "heybox"   => Right(ResearchPlatform.Heybox)
      case "douyin"   => Right(ResearchPlatform.Douyin)
      case other       => Left(s"Unsupported research platform: $other")

  given Encoder[ResearchPlatform] = Encoder.encodeString.contramap(toString)
  given Decoder[ResearchPlatform] = Decoder.decodeString.emap(fromString)
