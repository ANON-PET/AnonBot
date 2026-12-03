package qqbot.infrastructure.config

import scala.util.Try

final case class DatabasePoolSize private (value: Int)

object DatabasePoolSize:
  def fromString(raw: String): Either[String, DatabasePoolSize] =
    Try(raw.trim.toInt).toEither
      .left
      .map(_ => "QQBOT_DB_POOL_SIZE must be an integer")
      .flatMap(fromInt)

  def fromInt(value: Int): Either[String, DatabasePoolSize] =
    if value >= 1 && value <= 50 then Right(DatabasePoolSize(value))
    else Left("QQBOT_DB_POOL_SIZE must be between 1 and 50")
