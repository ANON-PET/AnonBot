package qqbot.microservices.templates.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.templates.objects.BotTemplate

final case class ListBotTemplatesResponse(templates: List[BotTemplate])

object ListBotTemplatesResponse:
  given Encoder[ListBotTemplatesResponse] = deriveEncoder[ListBotTemplatesResponse]
  given Decoder[ListBotTemplatesResponse] = deriveDecoder[ListBotTemplatesResponse]
