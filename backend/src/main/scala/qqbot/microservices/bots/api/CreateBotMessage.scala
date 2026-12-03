package qqbot.microservices.bots.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotStatus
import qqbot.microservices.bots.objects.BotPersona
import qqbot.microservices.bots.objects.{AvatarUrl, BotName}
import qqbot.microservices.bots.objects.apiTypes.CreateBotResponse
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.infrastructure.api.APIMessage
import qqbot.shared.model.BackendError
import qqbot.microservices.templates.objects.BotTemplateId
import qqbot.microservices.templates.tables.BotTemplateTable.BotTemplateTable

import java.sql.Connection

final case class CreateBotMessage(
  trustedUserId: UserId,
  templateId: Option[BotTemplateId],
  name: BotName,
  avatarUrl: Option[AvatarUrl]
) extends APIMessage[CreateBotResponse]:
  override def plan(connection: Connection): IO[CreateBotResponse] =
    for
      template <- templateId match
        case Some(id) =>
          BotTemplateTable
            .findById(connection, id)
            .flatMap(
              IO.fromOption(_)(
                BackendError.NotFound("BotTemplate", id.value.toString)
              )
            )
            .map(Some.apply)
        case None => IO.pure(None)
      persona = template
        .map(_.defaultPersona)
        .getOrElse(BotPersona.empty)
      bot <- BotProfileTable.insert(
        connection,
        trustedUserId,
        templateId,
        name,
        avatarUrl,
        persona,
        BotStatus.Draft
      )
    yield CreateBotResponse(bot)

object CreateBotMessage:
  given Encoder[CreateBotMessage] = deriveEncoder[CreateBotMessage]
  given Decoder[CreateBotMessage] = deriveDecoder[CreateBotMessage]
