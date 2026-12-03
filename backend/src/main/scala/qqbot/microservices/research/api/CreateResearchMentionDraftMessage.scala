package qqbot.microservices.research.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.{BilibiliVideoId, HeyboxLinkId, ResearchCandidateId, ResearchMentionText, ResearchPlatform}
import qqbot.microservices.research.objects.apiTypes.ResearchMentionDraftResponse
import qqbot.microservices.research.tables.ResearchCandidateTable.ResearchCandidateTable
import qqbot.microservices.research.tables.ResearchMentionProfileTable.ResearchMentionProfileTable
import qqbot.microservices.research.tables.ResearchMentionDraftTable.ResearchMentionDraftTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class CreateResearchMentionDraftMessage(
  trustedUserId: UserId, candidateId: ResearchCandidateId, text: ResearchMentionText
) extends APIMessage[ResearchMentionDraftResponse]:
  override def plan(connection: Connection): IO[ResearchMentionDraftResponse] =
    for
      candidate <- ResearchCandidateTable.findByIdAndOwner(connection, candidateId, trustedUserId)
        .flatMap(IO.fromOption(_)(BackendError.NotFound("ResearchCandidate", candidateId.value.toString)))
      _ <- IO.fromEither((candidate.source.platform match
        case ResearchPlatform.Bilibili => BilibiliVideoId.fromSourceUrl(candidate.source.sourceUrl).map(_ => ())
        case ResearchPlatform.Heybox => HeyboxLinkId.fromSourceUrl(candidate.source.sourceUrl).map(_ => ())
        case ResearchPlatform.Douyin => Left("抖音不支持公开 @ 评论")
      ).left.map(BackendError.Validation.apply))
      profile <- ResearchMentionProfileTable.find(connection, trustedUserId, candidate.source.platform)
        .flatMap(IO.fromOption(_)(BackendError.Conflict("先设置本平台的 @ 账号")))
      draft <- ResearchMentionDraftTable.insertIfAbsent(connection, trustedUserId,
        candidate.source, profile, text)
        .flatMap(IO.fromOption(_)(BackendError.Conflict("这条资料已经有 @ 草稿")))
    yield ResearchMentionDraftResponse(draft)
