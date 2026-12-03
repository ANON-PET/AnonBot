package qqbot.microservices.research.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.{ResearchMentionDraftId, ResearchMentionText}
import qqbot.microservices.research.objects.apiTypes.ResearchMentionDraftResponse
import qqbot.microservices.research.tables.ResearchMentionDraftTable.ResearchMentionDraftTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class UpdateResearchMentionDraftMessage(
  trustedUserId: UserId, draftId: ResearchMentionDraftId, text: ResearchMentionText
) extends APIMessage[ResearchMentionDraftResponse]:
  override def plan(connection: Connection): IO[ResearchMentionDraftResponse] =
    ResearchMentionDraftTable.updateText(connection, draftId, trustedUserId, text)
      .flatMap(IO.fromOption(_)(BackendError.Conflict("只能编辑未确认的 @ 草稿")))
      .map(ResearchMentionDraftResponse.apply)
