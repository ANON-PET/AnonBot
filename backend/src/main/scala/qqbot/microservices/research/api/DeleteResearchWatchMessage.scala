package qqbot.microservices.research.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.ResearchWatchId
import qqbot.microservices.research.objects.apiTypes.DeleteResearchWatchResponse
import qqbot.microservices.research.tables.ResearchWatchTable.ResearchWatchTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class DeleteResearchWatchMessage(trustedUserId: UserId, watchId: ResearchWatchId)
    extends APIMessage[DeleteResearchWatchResponse]:
  override def plan(connection: Connection): IO[DeleteResearchWatchResponse] =
    ResearchWatchTable.deleteByIdAndOwner(connection, watchId, trustedUserId).flatMap {
      case true => IO.pure(DeleteResearchWatchResponse(watchId))
      case false => IO.raiseError(BackendError.NotFound("ResearchWatch", watchId.value.toString))
    }
