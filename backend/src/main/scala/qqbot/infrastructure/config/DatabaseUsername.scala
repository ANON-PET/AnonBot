package qqbot.infrastructure.config

final case class DatabaseUsername private (value: String)

object DatabaseUsername:
  def fromString(raw: String): Either[String, DatabaseUsername] =
    val normalized = raw.trim
    if normalized.nonEmpty then Right(DatabaseUsername(normalized))
    else Left("QQBOT_DB_USER must not be empty")
