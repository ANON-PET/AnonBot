package qqbot.microservices.templates.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotPersona

final case class BotTemplate(
  id: BotTemplateId,
  name: TemplateName,
  description: TemplateDescription,
  previewImageUrl: Option[PreviewImageUrl],
  category: TemplateCategory,
  defaultPersona: BotPersona
)

object BotTemplate:
  given Encoder[BotTemplate] = deriveEncoder[BotTemplate]
  given Decoder[BotTemplate] = deriveDecoder[BotTemplate]
