package qqbot.microservices.templates.objects

import io.circe.{Decoder, Encoder}

enum TemplateCategory:
  case Community
  case Study
  case Entertainment
  case Companion

object TemplateCategory:
  def toString(category: TemplateCategory): String =
    category match
      case TemplateCategory.Community     => "community"
      case TemplateCategory.Study         => "study"
      case TemplateCategory.Entertainment => "entertainment"
      case TemplateCategory.Companion     => "companion"

  def fromString(value: String): Either[String, TemplateCategory] =
    value.trim.toLowerCase match
      case "community"     => Right(TemplateCategory.Community)
      case "study"         => Right(TemplateCategory.Study)
      case "entertainment" => Right(TemplateCategory.Entertainment)
      case "companion"     => Right(TemplateCategory.Companion)
      case other           => Left(s"Unsupported TemplateCategory value: $other")

  given Encoder[TemplateCategory] = Encoder.encodeString.contramap(toString)
  given Decoder[TemplateCategory] = Decoder.decodeString.emap(fromString)
