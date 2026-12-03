package qqbot.microservices.bots.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.{AvatarUrl, BotName}
import qqbot.microservices.templates.objects.BotTemplateId

final case class CreateBotRequest(
  templateId: Option[BotTemplateId],
  name: BotName,
  avatarUrl: Option[AvatarUrl]
)

object CreateBotRequest:
  given Encoder[CreateBotRequest] = deriveEncoder[CreateBotRequest]
  given Decoder[CreateBotRequest] = deriveDecoder[CreateBotRequest]
