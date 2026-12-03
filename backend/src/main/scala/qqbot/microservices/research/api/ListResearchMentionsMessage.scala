package qqbot.microservices.research.api

import cats.effect.IO
import qqbot.infrastructure.api.NoRequestMessage
import qqbot.infrastructure.research.ResearchMentionPublisher
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.ResearchPlatform
import qqbot.microservices.research.objects.apiTypes.ListResearchMentionsResponse
import qqbot.microservices.research.tables.ResearchMentionProfileTable.ResearchMentionProfileTable
import qqbot.microservices.research.tables.ResearchMentionDraftTable.ResearchMentionDraftTable
import java.sql.Connection

final case class ListResearchMentionsMessage(trustedUserId: UserId)
    extends NoRequestMessage[ListResearchMentionsResponse]:
  override def plan(connection: Connection): IO[ListResearchMentionsResponse] =
    for
      profiles <- ResearchMentionProfileTable.list(connection, trustedUserId)
      drafts <- ResearchMentionDraftTable.list(connection, trustedUserId)
      configured <- ResearchMentionPublisher.configuredPlatforms
    yield ListResearchMentionsResponse(profiles, drafts,
      configured.contains(ResearchPlatform.Bilibili), configured.contains(ResearchPlatform.Heybox))
