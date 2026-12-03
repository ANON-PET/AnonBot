package qqbot.microservices.research.api

import cats.effect.IO
import qqbot.infrastructure.api.NoRequestMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.apiTypes.ListResearchWatchesResponse
import qqbot.microservices.research.tables.ResearchCandidateTable.ResearchCandidateTable
import qqbot.microservices.research.tables.ResearchWatchTable.ResearchWatchTable

import java.sql.Connection

final case class ListResearchWatchesMessage(trustedUserId: UserId)
    extends NoRequestMessage[ListResearchWatchesResponse]:
  override def plan(connection: Connection): IO[ListResearchWatchesResponse] =
    for
      watches <- ResearchWatchTable.listByOwner(connection, trustedUserId)
      candidates <- ResearchCandidateTable.listByOwner(connection, trustedUserId)
    yield ListResearchWatchesResponse(watches, candidates)
