package qqbot.microservices.accounts.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserAccount

final case class GetCurrentUserResponse(user: UserAccount)

object GetCurrentUserResponse:
  given Encoder[GetCurrentUserResponse] = deriveEncoder[GetCurrentUserResponse]
  given Decoder[GetCurrentUserResponse] = deriveDecoder[GetCurrentUserResponse]
