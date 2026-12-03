package qqbot.microservices.accounts.tables.UserSessionTable

import cats.effect.IO

import java.sql.Connection

object UserSessionTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS user_sessions (
      |  id BIGSERIAL PRIMARY KEY,
      |  user_id BIGINT NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
      |  token_hash TEXT NOT NULL UNIQUE,
      |  expires_at TIMESTAMPTZ NOT NULL,
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  CHECK (length(token_hash) = 64)
      |)
      |""".stripMargin

  private val createUserIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS user_sessions_user_id_idx
      |ON user_sessions(user_id)
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(createUserIndexSql)
      finally statement.close()
    }.void
