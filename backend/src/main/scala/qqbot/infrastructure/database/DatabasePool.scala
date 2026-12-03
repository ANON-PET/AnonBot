package qqbot.infrastructure.database

import cats.effect.{IO, Resource}
import com.zaxxer.hikari.{HikariConfig, HikariDataSource}
import qqbot.infrastructure.config.DatabaseConfig

import java.sql.Connection
import javax.sql.DataSource

object DatabasePool:
  def resource(config: DatabaseConfig): Resource[IO, HikariDataSource] =
    Resource.make(
      IO.blocking {
        val hikariConfig = new HikariConfig()
        hikariConfig.setJdbcUrl(config.jdbcUrl.value)
        hikariConfig.setUsername(config.username.value)
        hikariConfig.setPassword(config.password.value)
        hikariConfig.setMaximumPoolSize(config.poolSize.value)
        hikariConfig.setPoolName("qqbot-database-pool")
        hikariConfig.addDataSourceProperty("tcpKeepAlive", "true")
        new HikariDataSource(hikariConfig)
      }
    )(dataSource => IO.blocking(dataSource.close()))

  def withConnection[Result](
    dataSource: DataSource
  )(use: Connection => IO[Result]): IO[Result] =
    Resource
      .fromAutoCloseable(IO.blocking(dataSource.getConnection))
      .use(use)
