package qqbot.microservices.research.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.{ResearchPlatform, ResearchPreference, ResearchSearchQuery}
import qqbot.microservices.research.objects.apiTypes.CreateResearchWatchResponse
import qqbot.microservices.research.tables.ResearchWatchTable.ResearchWatchTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class CreateResearchWatchMessage(
  trustedUserId: UserId,
  platform: ResearchPlatform,
  query: ResearchSearchQuery,
  preference: ResearchPreference
) extends APIMessage[CreateResearchWatchResponse]:
  override def plan(connection: Connection): IO[CreateResearchWatchResponse] =
    platform match
      case ResearchPlatform.Douyin =>
        IO.raiseError(BackendError.Validation("每日发现首版只支持 B站和小黑盒"))
      case ResearchPlatform.Bilibili | ResearchPlatform.Heybox =>
        ResearchWatchTable.insert(connection, trustedUserId, platform, query, preference)
          .map(CreateResearchWatchResponse.apply)
