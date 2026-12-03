package qqbot.infrastructure.config

final case class DatabaseConfig(
  jdbcUrl: JdbcUrl,
  username: DatabaseUsername,
  password: DatabasePassword,
  poolSize: DatabasePoolSize
)
