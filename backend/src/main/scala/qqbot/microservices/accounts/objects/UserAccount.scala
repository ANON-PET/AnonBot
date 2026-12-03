package qqbot.microservices.accounts.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.shared.model.Timestamp

final case class UserAccount(
  id: UserId,
  username: Username,
  displayName: DisplayName,
  role: UserRole,
  createdAt: Timestamp
)

object UserAccount:
  given Encoder[UserAccount] = deriveEncoder[UserAccount]
  given Decoder[UserAccount] = deriveDecoder[UserAccount]
