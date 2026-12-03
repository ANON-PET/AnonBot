package qqbot.microservices.research.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.apiTypes.ListResearchItemsResponse
import qqbot.microservices.research.tables.ResearchItemTable.ResearchItemTable

import java.sql.Connection

final case class ListResearchItemsMessage(
  trustedUserId: UserId
) extends APIMessage[ListResearchItemsResponse]:
  override def plan(connection: Connection): IO[ListResearchItemsResponse] =
    ResearchItemTable.listByOwnerId(connection, trustedUserId)
      .map(ListResearchItemsResponse.apply)

object ListResearchItemsMessage:
  given Encoder[ListResearchItemsMessage] = deriveEncoder[ListResearchItemsMessage]
  given Decoder[ListResearchItemsMessage] = deriveDecoder[ListResearchItemsMessage]
