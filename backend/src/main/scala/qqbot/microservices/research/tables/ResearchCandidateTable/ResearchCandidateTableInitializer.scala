package qqbot.microservices.research.tables.ResearchCandidateTable

import cats.effect.IO
import java.sql.Connection

object ResearchCandidateTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS research_candidates (
      |  id BIGSERIAL PRIMARY KEY,
      |  watch_id BIGINT NOT NULL REFERENCES research_watches(id) ON DELETE CASCADE,
      |  source_url TEXT NOT NULL CHECK (length(source_url) BETWEEN 1 AND 2048),
      |  title TEXT NOT NULL CHECK (length(title) BETWEEN 1 AND 200),
      |  description TEXT CHECK (description IS NULL OR length(description) <= 2000),
      |  author TEXT CHECK (author IS NULL OR length(author) <= 200),
      |  match_count SMALLINT NOT NULL CHECK (match_count BETWEEN 1 AND 100),
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  UNIQUE (watch_id, source_url)
      |)
      |""".stripMargin

  private val createWatchIndexSql =
    "CREATE INDEX IF NOT EXISTS research_candidates_watch_created_idx ON research_candidates(watch_id, created_at DESC)"

  def initialize(connection: Connection): IO[Unit] = IO.blocking {
    val statement = connection.createStatement()
    try
      statement.executeUpdate(createTableSql)
      statement.executeUpdate(createWatchIndexSql)
    finally statement.close()
  }.void
