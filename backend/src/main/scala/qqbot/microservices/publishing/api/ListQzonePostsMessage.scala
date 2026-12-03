package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.NoRequestMessage
import qqbot.infrastructure.publishing.SnowLumaQzoneClient
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTable
import qqbot.microservices.publishing.objects.apiTypes.ListQzonePostsResponse
import qqbot.microservices.publishing.tables.QzonePostTable.QzonePostTable

import java.sql.Connection

final case class ListQzonePostsMessage(trustedUserId: UserId)
    extends NoRequestMessage[ListQzonePostsResponse]:
  override def plan(connection: Connection): IO[ListQzonePostsResponse] =
    for
      posts <- QzonePostTable.listByOwner(connection, trustedUserId)
      client <- SnowLumaQzoneClient.load
      owned <- client match
        case Some(value) =>
          BotDeploymentTable.isOwnedOneBotAccount(connection, trustedUserId, value.expectedAccount)
        case None => IO.pure(false)
    yield ListQzonePostsResponse(posts, owned)
