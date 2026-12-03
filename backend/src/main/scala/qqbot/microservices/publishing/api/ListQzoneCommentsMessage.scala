package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.NoRequestMessage
import qqbot.infrastructure.publishing.SnowLumaQzoneClient
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.publishing.objects.apiTypes.ListQzoneCommentsResponse
import qqbot.microservices.publishing.tables.QzoneAllowedAccountTable.QzoneAllowedAccountTable
import qqbot.microservices.publishing.tables.QzoneCommentTable.QzoneCommentTable
import java.sql.Connection

final case class ListQzoneCommentsMessage(trustedUserId: UserId)
    extends NoRequestMessage[ListQzoneCommentsResponse]:
  override def plan(connection: Connection): IO[ListQzoneCommentsResponse] =
    for
      accounts <- QzoneAllowedAccountTable.list(connection, trustedUserId)
      comments <- QzoneCommentTable.list(connection, trustedUserId)
      publisher <- ValidateQzonePublisherMessage(trustedUserId).plan(connection)
        .attempt.map(_.toOption.map(_.expectedAccount))
    yield ListQzoneCommentsResponse(accounts, comments, publisher)
