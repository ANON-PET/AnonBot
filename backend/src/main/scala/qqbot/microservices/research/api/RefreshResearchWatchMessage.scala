package qqbot.microservices.research.api

import cats.effect.IO
import cats.syntax.all.*
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.database.DatabaseTransaction
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.{BilibiliVideoId, HeyboxLinkId, ResearchMatchCount, ResearchMentionText, ResearchPlatform, ResearchWatchId, ResearchSourceUrl}
import qqbot.microservices.research.tables.ResearchCandidateTable.ResearchCandidateTable
import qqbot.microservices.research.tables.ResearchWatchTable.ResearchWatchTable
import qqbot.microservices.research.tables.ResearchMentionProfileTable.ResearchMentionProfileTable
import qqbot.microservices.research.tables.ResearchMentionDraftTable.ResearchMentionDraftTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class RefreshResearchWatchMessage(trustedUserId: UserId, watchId: ResearchWatchId)
    extends APIMessage[Unit]:
  override def plan(connection: Connection): IO[Unit] =
    for
      watch <- ResearchWatchTable.findByIdAndOwner(connection, watchId, trustedUserId)
        .flatMap(IO.fromOption(_)(BackendError.NotFound("ResearchWatch", watchId.value.toString)))
      _ <- ResearchWatchTable.markAttempt(connection, watchId)
      discovered <- DiscoverResearchSourcesMessage(
        trustedUserId, watch.platform, watch.query, watch.preference
      ).plan(connection)
      _ <- DatabaseTransaction.run(connection) {
        ResearchMentionProfileTable.find(connection, trustedUserId, watch.platform).flatMap { profile =>
        discovered.sources.traverse_ { candidate =>
          IO.fromEither(ResearchMatchCount.fromInt(candidate.matchedTerms.size.min(100))
            .left.map(BackendError.Validation.apply))
            .flatMap(count => ResearchCandidateTable.insertIfAbsent(connection, watchId, candidate, count)) *>
          profile.filter(_ => commentable(candidate.source.sourceUrl)).traverse_(value => ResearchMentionDraftTable.insertIfAbsent(
            connection, trustedUserId, candidate.source, value,
            ResearchMentionText.suggest(value, candidate.source)
          ).void)
        } *> ResearchWatchTable.markChecked(connection, watchId)
        }
      }
    yield ()

  private def commentable(source: ResearchSourceUrl): Boolean = source.platform match
    case ResearchPlatform.Bilibili => BilibiliVideoId.fromSourceUrl(source).isRight
    case ResearchPlatform.Heybox => HeyboxLinkId.fromSourceUrl(source).isRight
    case ResearchPlatform.Douyin => false
