package qqbot.infrastructure.server

import cats.effect.{IO, IOApp, Resource}
import org.http4s.ember.server.EmberServerBuilder
import qqbot.infrastructure.config.ApplicationConfig
import qqbot.infrastructure.database.{DatabaseInitializer, DatabasePool}
import qqbot.infrastructure.http.HttpApiRoutes
import qqbot.infrastructure.publishing.QzonePostWorker
import qqbot.infrastructure.research.ResearchDiscoveryWorker
import qqbot.infrastructure.research.ResearchMentionWorker

object Main extends IOApp.Simple:
  override def run: IO[Unit] =
    ApplicationConfig.load.flatMap { config =>
      val application =
        for
          dataSource <- DatabasePool.resource(config.database)
          _ <- Resource.eval(
            DatabasePool.withConnection(dataSource)(
              DatabaseInitializer.initialize
            )
          )
          _ <- QzonePostWorker.resource(dataSource)
          _ <- ResearchDiscoveryWorker.resource(dataSource)
          _ <- ResearchMentionWorker.resource(dataSource)
          server <- EmberServerBuilder
            .default[IO]
            .withHost(config.serverHost)
            .withPort(config.serverPort)
            .withHttpWebSocketApp(webSocketBuilder =>
              HttpApiRoutes.routes(dataSource, webSocketBuilder).orNotFound
            )
            .build
        yield server

      application.useForever
    }
