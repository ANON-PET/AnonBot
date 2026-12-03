package qqbot.microservices.research.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.ResearchMentionDraftId
import qqbot.microservices.research.objects.apiTypes.DeleteResearchMentionDraftResponse
import qqbot.microservices.research.tables.ResearchMentionDraftTable.ResearchMentionDraftTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class DeleteResearchMentionDraftMessage(trustedUserId: UserId, draftId: ResearchMentionDraftId)
    extends APIMessage[DeleteResearchMentionDraftResponse]:
  override def plan(connection: Connection): IO[DeleteResearchMentionDraftResponse] =
    ResearchMentionDraftTable.delete(connection, draftId, trustedUserId)
      .flatMap(deleted => IO.raiseUnless(deleted)(BackendError.Conflict("只能删除未发布的 @ 草稿")))
      .as(DeleteResearchMentionDraftResponse(draftId))
