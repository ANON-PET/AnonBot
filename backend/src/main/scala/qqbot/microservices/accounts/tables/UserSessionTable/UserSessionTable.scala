package qqbot.microservices.accounts.tables.UserSessionTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.{SessionId, UserId}
import qqbot.microservices.accounts.objects.UserSession
import qqbot.microservices.accounts.objects.TokenHash
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet, Timestamp as SqlTimestamp}

object UserSessionTable:
  private val insertSql =
    """
      |INSERT INTO user_sessions (user_id, token_hash, expires_at)
      |VALUES (?, ?, ?)
      |RETURNING id, user_id, expires_at, created_at
      |""".stripMargin

  def insert(
    connection: Connection,
    userId: UserId,
    tokenHash: TokenHash,
    expiresAt: Timestamp
  ): IO[UserSession] =
    IO.blocking {
      val statement = connection.prepareStatement(insertSql)
      try
        statement.setLong(1, userId.value)
        statement.setString(2, tokenHash.value)
        statement.setTimestamp(3, SqlTimestamp.from(expiresAt.value))
        val rows = statement.executeQuery()
        try
          if rows.next() then readSession(rows)
          else throw new IllegalStateException("Session insert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val findActiveUserIdByTokenHashSql =
    """
      |SELECT user_id
      |FROM user_sessions
      |WHERE token_hash = ?
      |  AND expires_at > CURRENT_TIMESTAMP
      |""".stripMargin

  def findActiveUserIdByTokenHash(
    connection: Connection,
    tokenHash: TokenHash
  ): IO[Option[UserId]] =
    IO.blocking {
      val statement = connection.prepareStatement(findActiveUserIdByTokenHashSql)
      try
        statement.setString(1, tokenHash.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then
            Some(readStored("user_id", rows.getLong("user_id"))(UserId.fromLong))
          else None
        finally rows.close()
      finally statement.close()
    }

  private def readSession(rows: ResultSet): UserSession =
    UserSession(
      id = readStored("id", rows.getLong("id"))(SessionId.fromLong),
      userId = readStored("user_id", rows.getLong("user_id"))(UserId.fromLong),
      expiresAt = Timestamp.fromInstant(rows.getTimestamp("expires_at").toInstant),
      createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant)
    )

  private def readStored[Value](
    columnName: String,
    rawValue: Long
  )(parse: Long => Either[String, Value]): Value =
    parse(rawValue).fold(
      error => throw new IllegalStateException(s"Invalid $columnName: $error"),
      identity
    )
