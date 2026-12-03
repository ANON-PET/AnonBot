package qqbot.microservices.publishing.api

import cats.effect.IO
import qqbot.infrastructure.api.NoRequestMessage
import qqbot.infrastructure.publishing.SnowLumaQzoneClient
import qqbot.microservices.publishing.objects.QzonePostDraft
import qqbot.microservices.publishing.tables.QzonePostTable.QzonePostTable

import java.sql.Connection

final case class PublishDueQzonePostsMessage()
    extends NoRequestMessage[Unit]:
  override def plan(connection: Connection): IO[Unit] =
    SnowLumaQzoneClient.load.flatMap {
      case None => IO.unit
      case Some(client) =>
        QzonePostTable.markInterrupted(connection) *>
          QzonePostTable.claimDue(connection)
            .flatMap(posts => IO.traverse(posts)(publishOne(connection, client)).void)
    }

  private def publishOne(
    connection: Connection,
    client: SnowLumaQzoneClient
  )(post: QzonePostDraft): IO[Unit] =
    (ValidateQzonePublisherMessage(post.ownerId).plan(connection) *>
      client.publish(post)).attempt.flatMap {
      case Right(remoteTid) =>
        QzonePostTable.markPublished(connection, post.id, remoteTid).void
      case Left(_) =>
        QzonePostTable.markFailed(
          connection,
          post.id,
          "发布未确认成功；请先在 QQ 空间核对，避免重复发送"
        ).void
    }
