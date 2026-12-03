package qqbot.microservices.research.api

import cats.effect.IO
import cats.syntax.all.*
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.research.ResearchMentionPublisher
import qqbot.microservices.research.objects.{ResearchMentionDraft, ResearchPlatform}
import qqbot.microservices.research.tables.ResearchMentionDraftTable.ResearchMentionDraftTable
import qqbot.microservices.research.tables.ResearchMentionProfileTable.ResearchMentionProfileTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class PublishApprovedResearchMentionsMessage(platform: ResearchPlatform)
    extends APIMessage[Unit]:
  override def plan(connection: Connection): IO[Unit] =
    ResearchMentionDraftTable.markInterrupted(connection) *>
      ResearchMentionDraftTable.claim(connection, platform).flatMap(_.traverse_(publishOne(connection)))

  private def publishOne(connection: Connection)(draft: ResearchMentionDraft): IO[Unit] =
    (for
      profile <- ResearchMentionProfileTable.find(connection, draft.ownerId, draft.platform)
        .flatMap(IO.fromOption(_)(BackendError.Conflict("@ 账号配置已移除")))
      _ <- IO.raiseUnless(profile.accountId == draft.accountId &&
        profile.displayName == draft.displayName)(BackendError.Conflict("@ 账号配置已改变"))
      result <- ResearchMentionPublisher.publish(draft)
    yield result).attempt.flatMap {
      case Right(remoteId) => ResearchMentionDraftTable.markPublished(connection, draft.id, remoteId).void
      case Left(_) => ResearchMentionDraftTable.markFailed(connection, draft.id,
        "发布未确认或账号配置已变化；请先到原帖核对，不会自动重试").void
    }
