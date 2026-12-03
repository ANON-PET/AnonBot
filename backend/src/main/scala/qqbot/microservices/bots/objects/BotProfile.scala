package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.shared.model.Timestamp
import qqbot.microservices.templates.objects.BotTemplateId

final case class BotProfile(
  id: BotId,
  ownerId: UserId,
  templateId: Option[BotTemplateId],
  name: BotName,
  avatarUrl: Option[AvatarUrl],
  persona: BotPersona,
  status: BotStatus,
  createdAt: Timestamp
)

object BotProfile:
  given Encoder[BotProfile] = deriveEncoder[BotProfile]
  given Decoder[BotProfile] = deriveDecoder[BotProfile]
