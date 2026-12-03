package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

enum ModelProviderName:
  case DeepSeek
  case Ollama

object ModelProviderName:
  def toString(provider: ModelProviderName): String =
    provider match
      case ModelProviderName.DeepSeek => "deepseek"
      case ModelProviderName.Ollama   => "ollama"

  def fromString(raw: String): Either[String, ModelProviderName] =
    raw.trim.toLowerCase match
      case "deepseek" => Right(ModelProviderName.DeepSeek)
      case "ollama"   => Right(ModelProviderName.Ollama)
      case other       => Left(s"Unsupported ModelProviderName value: $other")

  given Encoder[ModelProviderName] = Encoder.encodeString.contramap(toString)
  given Decoder[ModelProviderName] = Decoder.decodeString.emap(fromString)
