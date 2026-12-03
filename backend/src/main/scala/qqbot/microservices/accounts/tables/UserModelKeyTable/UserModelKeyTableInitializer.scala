package qqbot.microservices.accounts.tables.UserModelKeyTable

import cats.effect.IO
import java.sql.Connection

object UserModelKeyTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS user_model_keys (
      |  user_id BIGINT NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
      |  purpose TEXT NOT NULL CHECK (purpose IN ('chat', 'assistant')),
      |  protected_key TEXT NOT NULL CHECK (length(protected_key) BETWEEN 1 AND 2000),
      |  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  PRIMARY KEY (user_id, purpose)
      |)
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] = IO.blocking {
    val statement = connection.createStatement()
    try statement.executeUpdate(createTableSql)
    finally statement.close()
  }.void
