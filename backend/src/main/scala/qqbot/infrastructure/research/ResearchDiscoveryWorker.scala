package qqbot.infrastructure.research

import cats.effect.{IO, Resource}
import cats.syntax.all.*
import org.slf4j.LoggerFactory
import qqbot.infrastructure.database.DatabasePool
import qqbot.microservices.research.api.RefreshResearchWatchMessage
import qqbot.microservices.research.tables.ResearchWatchTable.ResearchWatchTable
import qqbot.shared.model.BackendError

import javax.sql.DataSource
import scala.concurrent.duration.*

object ResearchDiscoveryWorker:
  private val logger = LoggerFactory.getLogger(getClass)

  def resource(dataSource: DataSource): Resource[IO, Unit] =
    Resource.make(loop(dataSource).start)(_.cancel).map(_ => ())

  private def loop(dataSource: DataSource): IO[Unit] =
    val check = for
      due <- DatabasePool.withConnection(dataSource)(ResearchWatchTable.listDue)
      _ <- due.traverse_ { watch =>
        DatabasePool.withConnection(dataSource) { connection =>
          RefreshResearchWatchMessage(watch.ownerId, watch.id).plan(connection)
        }.handleErrorWith { error =>
          val message = error match
            case BackendError.Conflict(details) => details
            case BackendError.Validation(details) => details
            case _ => "每日发现暂时失败，请检查后端与 RSSHub 服务后重试"
          DatabasePool.withConnection(dataSource) { connection =>
            ResearchWatchTable.markFailed(connection, watch.id, message)
          }.attempt.void *> IO.delay(logger.warn(s"Research watch ${watch.id.value} scan failed: ${error.getClass.getSimpleName}"))
        }
      }
    yield ()
    check.handleErrorWith { error =>
      IO.delay(logger.warn(s"Research watch scan could not start: ${error.getClass.getSimpleName}"))
    } *> IO.sleep(1.minute) *> IO.defer(loop(dataSource))
