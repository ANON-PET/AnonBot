package qqbot.infrastructure.publishing

import cats.effect.{IO, Resource}
import cats.syntax.all.*
import org.slf4j.LoggerFactory
import qqbot.infrastructure.database.DatabasePool
import qqbot.microservices.publishing.api.PublishDueQzonePostsMessage
import qqbot.microservices.publishing.api.PublishDueQzoneCommentsMessage

import javax.sql.DataSource
import scala.concurrent.duration.*

object QzonePostWorker:
  private val logger = LoggerFactory.getLogger(getClass)

  def resource(dataSource: DataSource): Resource[IO, Unit] =
    Resource.make(loop(dataSource).start)(_.cancel).map(_ => ())

  private def loop(dataSource: DataSource): IO[Unit] =
    DatabasePool.withConnection(dataSource)(
      connection => PublishDueQzonePostsMessage().plan(connection) *>
        PublishDueQzoneCommentsMessage().plan(connection)
    ).handleErrorWith { _ =>
      IO.delay(logger.warn("QQ space publishing check failed; approved drafts remain reviewable"))
    } *> IO.sleep(30.seconds) *> IO.defer(loop(dataSource))
