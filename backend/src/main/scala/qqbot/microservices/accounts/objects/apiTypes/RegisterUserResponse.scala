package qqbot.microservices.accounts.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserAccount
import qqbot.microservices.accounts.objects.UserToken

final case class RegisterUserResponse(
  user: UserAccount,
  token: UserToken
)

object RegisterUserResponse:
  given Encoder[RegisterUserResponse] = deriveEncoder[RegisterUserResponse]
  given Decoder[RegisterUserResponse] = deriveDecoder[RegisterUserResponse]
