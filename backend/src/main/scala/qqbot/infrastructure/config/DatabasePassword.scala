package qqbot.infrastructure.config

final case class DatabasePassword private (value: String):
  override def toString: String = "DatabasePassword(**redacted**)"

object DatabasePassword:
  def fromString(raw: String): Either[String, DatabasePassword] =
    if raw.nonEmpty then Right(DatabasePassword(raw))
    else Left("QQBOT_DB_PASSWORD must not be empty")
