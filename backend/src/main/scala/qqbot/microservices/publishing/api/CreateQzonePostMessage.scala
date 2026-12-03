package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.publishing.objects.{QzonePostContent, QzoneVisibility}
import qqbot.microservices.publishing.objects.apiTypes.CreateQzonePostResponse
import qqbot.microservices.publishing.tables.QzonePostTable.QzonePostTable
import qqbot.shared.model.Timestamp

import java.sql.Connection

final case class CreateQzonePostMessage(
  trustedUserId: UserId,
  content: QzonePostContent,
  visibility: QzoneVisibility,
  scheduledAt: Timestamp
) extends APIMessage[CreateQzonePostResponse]:
  override def plan(connection: Connection): IO[CreateQzonePostResponse] =
    QzonePostTable.insert(connection, trustedUserId, content, visibility, scheduledAt)
      .map(CreateQzonePostResponse.apply)
