package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

enum GenerationFailureCode:
  case ProviderUnavailable
  case Timeout
  case RateLimited
  case InvalidApiKey
  case InsufficientBalance
  case RequestRejected
  case InvalidResponse

object GenerationFailureCode:
  def toString(code: GenerationFailureCode): String =
    code match
      case GenerationFailureCode.ProviderUnavailable => "provider_unavailable"
      case GenerationFailureCode.Timeout             => "timeout"
      case GenerationFailureCode.RateLimited         => "rate_limited"
      case GenerationFailureCode.InvalidApiKey       => "invalid_api_key"
      case GenerationFailureCode.InsufficientBalance => "insufficient_balance"
      case GenerationFailureCode.RequestRejected     => "request_rejected"
      case GenerationFailureCode.InvalidResponse     => "invalid_response"

  def fromString(raw: String): Either[String, GenerationFailureCode] =
    raw.trim.toLowerCase match
      case "provider_unavailable" => Right(GenerationFailureCode.ProviderUnavailable)
      case "timeout"              => Right(GenerationFailureCode.Timeout)
      case "rate_limited"         => Right(GenerationFailureCode.RateLimited)
      case "invalid_api_key"      => Right(GenerationFailureCode.InvalidApiKey)
      case "insufficient_balance" => Right(GenerationFailureCode.InsufficientBalance)
      case "request_rejected"     => Right(GenerationFailureCode.RequestRejected)
      case "invalid_response"     => Right(GenerationFailureCode.InvalidResponse)
      case other => Left(s"Unsupported GenerationFailureCode value: $other")

  given Encoder[GenerationFailureCode] = Encoder.encodeString.contramap(toString)
  given Decoder[GenerationFailureCode] = Decoder.decodeString.emap(fromString)
