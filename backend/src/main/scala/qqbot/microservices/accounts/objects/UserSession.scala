package qqbot.microservices.accounts.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.shared.model.Timestamp

final case class UserSession(
  id: SessionId,
  userId: UserId,
  expiresAt: Timestamp,
  createdAt: Timestamp
)

object UserSession:
  given Encoder[UserSession] = deriveEncoder[UserSession]
  given Decoder[UserSession] = deriveDecoder[UserSession]
