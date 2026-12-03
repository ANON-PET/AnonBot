package qqbot.infrastructure.http

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}

final case class ApiErrorResponse(
  code: ApiErrorCode,
  message: String
)

object ApiErrorResponse:
  given Encoder[ApiErrorResponse] = deriveEncoder[ApiErrorResponse]
  given Decoder[ApiErrorResponse] = deriveDecoder[ApiErrorResponse]
