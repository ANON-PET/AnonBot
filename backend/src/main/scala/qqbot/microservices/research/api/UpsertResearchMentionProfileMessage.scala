package qqbot.microservices.research.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.{ResearchMentionAccountId, ResearchMentionName, ResearchPlatform}
import qqbot.microservices.research.objects.apiTypes.ResearchMentionProfileResponse
import qqbot.microservices.research.tables.ResearchMentionProfileTable.ResearchMentionProfileTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class UpsertResearchMentionProfileMessage(
  trustedUserId: UserId, platform: ResearchPlatform,
  accountId: ResearchMentionAccountId, displayName: ResearchMentionName
) extends APIMessage[ResearchMentionProfileResponse]:
  override def plan(connection: Connection): IO[ResearchMentionProfileResponse] =
    IO.raiseWhen(platform == ResearchPlatform.Douyin)(
      BackendError.Validation("公开 @ 关注只支持 B站和小黑盒")
    ) *> ResearchMentionProfileTable.upsert(connection, trustedUserId, platform, accountId, displayName)
      .map(ResearchMentionProfileResponse.apply)
