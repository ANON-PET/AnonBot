package qqbot.infrastructure.model

import io.circe.{Decoder, Encoder}

enum ModelProviderMode:
  case DeepSeek
  case Ollama

object ModelProviderMode:
  given Encoder[ModelProviderMode] = Encoder.encodeString.contramap(_.toString.toLowerCase)
  given Decoder[ModelProviderMode] = Decoder.decodeString.emap(fromString)

  def fromString(raw: String): Either[String, ModelProviderMode] =
    raw.trim.toLowerCase match
      case "deepseek"              => Right(ModelProviderMode.DeepSeek)
      case "ollama"                => Right(ModelProviderMode.Ollama)
      case other =>
        Left(
          s"Unsupported model provider mode: $other. " +
            "Use deepseek or ollama"
        )
