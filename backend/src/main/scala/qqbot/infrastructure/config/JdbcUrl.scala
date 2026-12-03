package qqbot.infrastructure.config

final case class JdbcUrl private (value: String)

object JdbcUrl:
  def fromString(raw: String): Either[String, JdbcUrl] =
    val normalized = raw.trim
    if normalized.startsWith("jdbc:postgresql://") then Right(JdbcUrl(normalized))
    else Left("QQBOT_DB_URL must be a PostgreSQL JDBC URL")
