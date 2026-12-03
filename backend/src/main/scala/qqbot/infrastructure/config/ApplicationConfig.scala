package qqbot.infrastructure.config

import cats.effect.IO
import com.comcast.ip4s.{Host, Port}
import qqbot.shared.model.BackendError

final case class ApplicationConfig(
  serverHost: Host,
  serverPort: Port,
  database: DatabaseConfig
)

object ApplicationConfig:
  def load: IO[ApplicationConfig] =
    IO.delay(sys.env).flatMap { environment =>
      val parsed =
        for
          host <- parseHost(environment.getOrElse("QQBOT_HOST", "0.0.0.0"))
          port <- parsePort(environment.getOrElse("QQBOT_PORT", "8080"))
          jdbcUrl <- JdbcUrl.fromString(
            environment.getOrElse(
              "QQBOT_DB_URL",
              "jdbc:postgresql://localhost:5432/qqbot"
            )
          )
          username <- DatabaseUsername.fromString(
            environment.getOrElse("QQBOT_DB_USER", "qqbot")
          )
          passwordRaw <- environment
            .get("QQBOT_DB_PASSWORD")
            .toRight("QQBOT_DB_PASSWORD is required")
          password <- DatabasePassword.fromString(passwordRaw)
          poolSize <- DatabasePoolSize.fromString(
            environment.getOrElse("QQBOT_DB_POOL_SIZE", "10")
          )
        yield ApplicationConfig(
          serverHost = host,
          serverPort = port,
          database = DatabaseConfig(
            jdbcUrl = jdbcUrl,
            username = username,
            password = password,
            poolSize = poolSize
          )
        )

      IO.fromEither(parsed.left.map(BackendError.Validation.apply))
    }

  private def parseHost(raw: String): Either[String, Host] =
    Host.fromString(raw.trim).toRight("QQBOT_HOST is not a valid host")

  private def parsePort(raw: String): Either[String, Port] =
    Port.fromString(raw.trim).toRight("QQBOT_PORT is not a valid port")
