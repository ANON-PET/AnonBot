package qqbot.infrastructure.research

import cats.effect.{IO, Resource}
import cats.syntax.all.*
import org.slf4j.LoggerFactory
import qqbot.infrastructure.database.DatabasePool
import qqbot.microservices.research.api.PublishApprovedResearchMentionsMessage
import javax.sql.DataSource
import scala.concurrent.duration.*

object ResearchMentionWorker:
  private val logger = LoggerFactory.getLogger(getClass)

  def resource(dataSource: DataSource): Resource[IO, Unit] =
    Resource.make(loop(dataSource).start)(_.cancel).map(_ => ())

  private def loop(dataSource: DataSource): IO[Unit] =
    ResearchMentionPublisher.configuredPlatforms.flatMap(_.traverse_ { platform =>
      DatabasePool.withConnection(dataSource)(connection =>
        PublishApprovedResearchMentionsMessage(platform).plan(connection)
      )
    }).handleErrorWith(error => IO.delay(logger.warn(
      s"Research mention dispatch paused: ${error.getClass.getSimpleName}"
    ))) *> IO.sleep(30.seconds) *> IO.defer(loop(dataSource))
