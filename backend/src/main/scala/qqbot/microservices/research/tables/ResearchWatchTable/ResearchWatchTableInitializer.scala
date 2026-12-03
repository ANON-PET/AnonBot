package qqbot.microservices.research.tables.ResearchWatchTable

import cats.effect.IO
import java.sql.Connection

object ResearchWatchTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS research_watches (
      |  id BIGSERIAL PRIMARY KEY,
      |  owner_id BIGINT NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
      |  platform TEXT NOT NULL CHECK (platform IN ('bilibili', 'heybox')),
      |  query TEXT NOT NULL CHECK (length(trim(query)) BETWEEN 1 AND 100),
      |  preference TEXT NOT NULL CHECK (length(preference) <= 200),
      |  last_attempt_at TIMESTAMPTZ,
      |  last_checked_at TIMESTAMPTZ,
      |  last_error TEXT CHECK (last_error IS NULL OR length(last_error) <= 500),
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  UNIQUE (owner_id, platform, query, preference)
      |)
      |""".stripMargin

  private val createDueIndexSql =
    "CREATE INDEX IF NOT EXISTS research_watches_due_idx ON research_watches(last_checked_at)"

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(createDueIndexSql)
      finally statement.close()
    }.void
