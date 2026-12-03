package qqbot.microservices.research.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.ResearchItemId
import qqbot.microservices.research.objects.apiTypes.DeleteResearchItemResponse
import qqbot.microservices.research.tables.ResearchItemTable.ResearchItemTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class DeleteResearchItemMessage(
  trustedUserId: UserId,
  itemId: ResearchItemId
) extends APIMessage[DeleteResearchItemResponse]:
  override def plan(connection: Connection): IO[DeleteResearchItemResponse] =
    ResearchItemTable.deleteByIdAndOwnerId(connection, itemId, trustedUserId)
      .flatMap { deleted =>
        if deleted then IO.pure(DeleteResearchItemResponse(itemId))
        else IO.raiseError(BackendError.NotFound("ResearchItem", itemId.value.toString))
      }

object DeleteResearchItemMessage:
  given Encoder[DeleteResearchItemMessage] = deriveEncoder[DeleteResearchItemMessage]
  given Decoder[DeleteResearchItemMessage] = deriveDecoder[DeleteResearchItemMessage]
