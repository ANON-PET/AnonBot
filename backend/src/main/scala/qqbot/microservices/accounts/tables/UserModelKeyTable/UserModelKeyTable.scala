package qqbot.microservices.accounts.tables.UserModelKeyTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.{ModelKeyPurpose, ProtectedModelKey, UserId}

import java.sql.Connection

object UserModelKeyTable:
  private val findSql =
    "SELECT protected_key FROM user_model_keys WHERE user_id = ? AND purpose = ?"

  def find(connection: Connection, ownerId: UserId, purpose: ModelKeyPurpose): IO[Option[ProtectedModelKey]] =
    IO.blocking {
      val statement = connection.prepareStatement(findSql)
      try
        statement.setLong(1, ownerId.value)
        statement.setString(2, ModelKeyPurpose.toString(purpose))
        val rows = statement.executeQuery()
        try
          if rows.next() then Some(
            ProtectedModelKey.fromString(rows.getString(1))
              .fold(error => throw new IllegalStateException(error), identity)
          ) else None
        finally rows.close()
      finally statement.close()
    }

  private val upsertSql =
    """
      |INSERT INTO user_model_keys (user_id, purpose, protected_key)
      |VALUES (?, ?, ?)
      |ON CONFLICT (user_id, purpose)
      |DO UPDATE SET protected_key = EXCLUDED.protected_key, updated_at = CURRENT_TIMESTAMP
      |""".stripMargin

  def upsert(
    connection: Connection,
    ownerId: UserId,
    purpose: ModelKeyPurpose,
    protectedKey: ProtectedModelKey
  ): IO[Unit] = IO.blocking {
    val statement = connection.prepareStatement(upsertSql)
    try
      statement.setLong(1, ownerId.value)
      statement.setString(2, ModelKeyPurpose.toString(purpose))
      statement.setString(3, protectedKey.value)
      statement.executeUpdate()
    finally statement.close()
  }.void
