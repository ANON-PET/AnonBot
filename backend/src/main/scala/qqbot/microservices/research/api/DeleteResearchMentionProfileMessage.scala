package qqbot.microservices.research.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.ResearchPlatform
import qqbot.microservices.research.objects.apiTypes.DeleteResearchMentionProfileResponse
import qqbot.microservices.research.tables.ResearchMentionProfileTable.ResearchMentionProfileTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class DeleteResearchMentionProfileMessage(trustedUserId: UserId, platform: ResearchPlatform)
    extends APIMessage[DeleteResearchMentionProfileResponse]:
  override def plan(connection: Connection): IO[DeleteResearchMentionProfileResponse] =
    ResearchMentionProfileTable.delete(connection, trustedUserId, platform)
      .flatMap(deleted => IO.raiseUnless(deleted)(BackendError.NotFound("ResearchMentionProfile", ResearchPlatform.toString(platform))))
      .as(DeleteResearchMentionProfileResponse(platform))
