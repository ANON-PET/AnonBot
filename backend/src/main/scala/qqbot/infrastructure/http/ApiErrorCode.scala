package qqbot.infrastructure.http

import io.circe.{Decoder, Encoder}

enum ApiErrorCode:
  case Validation
  case NotFound
  case Conflict
  case Unauthorized
  case Forbidden
  case UnknownApi
  case Internal

object ApiErrorCode:
  def toString(code: ApiErrorCode): String =
    code match
      case ApiErrorCode.Validation   => "validation"
      case ApiErrorCode.NotFound     => "not_found"
      case ApiErrorCode.Conflict     => "conflict"
      case ApiErrorCode.Unauthorized => "unauthorized"
      case ApiErrorCode.Forbidden    => "forbidden"
      case ApiErrorCode.UnknownApi   => "unknown_api"
      case ApiErrorCode.Internal     => "internal"

  def fromString(raw: String): Either[String, ApiErrorCode] =
    raw.trim.toLowerCase match
      case "validation"   => Right(ApiErrorCode.Validation)
      case "not_found"    => Right(ApiErrorCode.NotFound)
      case "conflict"     => Right(ApiErrorCode.Conflict)
      case "unauthorized" => Right(ApiErrorCode.Unauthorized)
      case "forbidden"    => Right(ApiErrorCode.Forbidden)
      case "unknown_api"  => Right(ApiErrorCode.UnknownApi)
      case "internal"     => Right(ApiErrorCode.Internal)
      case other           => Left(s"Unsupported ApiErrorCode value: $other")

  given Encoder[ApiErrorCode] = Encoder.encodeString.contramap(toString)
  given Decoder[ApiErrorCode] = Decoder.decodeString.emap(fromString)
