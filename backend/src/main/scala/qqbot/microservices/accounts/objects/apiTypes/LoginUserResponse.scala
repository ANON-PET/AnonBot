package qqbot.microservices.accounts.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.{UserAccount, UserToken}

final case class LoginUserResponse(
  user: UserAccount,
  token: UserToken
)

object LoginUserResponse:
  given Encoder[LoginUserResponse] = deriveEncoder[LoginUserResponse]
  given Decoder[LoginUserResponse] = deriveDecoder[LoginUserResponse]
