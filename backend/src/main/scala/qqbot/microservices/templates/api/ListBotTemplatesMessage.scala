package qqbot.microservices.templates.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.NoRequestMessage
import qqbot.microservices.templates.objects.apiTypes.ListBotTemplatesResponse
import qqbot.microservices.templates.tables.BotTemplateTable.BotTemplateTable

import java.sql.Connection

final case class ListBotTemplatesMessage()
    extends NoRequestMessage[ListBotTemplatesResponse]:
  override def plan(connection: Connection): IO[ListBotTemplatesResponse] =
    BotTemplateTable
      .listAll(connection)
      .map(ListBotTemplatesResponse.apply)

object ListBotTemplatesMessage:
  given Encoder[ListBotTemplatesMessage] = deriveEncoder[ListBotTemplatesMessage]
  given Decoder[ListBotTemplatesMessage] = deriveDecoder[ListBotTemplatesMessage]
