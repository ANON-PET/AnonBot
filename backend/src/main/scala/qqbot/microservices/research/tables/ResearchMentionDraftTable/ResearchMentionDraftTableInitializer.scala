package qqbot.microservices.research.tables.ResearchMentionDraftTable

import cats.effect.IO
import java.sql.Connection

object ResearchMentionDraftTableInitializer:
  private val createSql = """
    |CREATE TABLE IF NOT EXISTS research_mention_drafts (
    |  id BIGSERIAL PRIMARY KEY,
    |  owner_id BIGINT NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    |  platform TEXT NOT NULL CHECK (platform IN ('bilibili', 'heybox')),
    |  source_url TEXT NOT NULL CHECK (length(source_url) BETWEEN 1 AND 2048),
    |  title TEXT NOT NULL CHECK (length(title) BETWEEN 1 AND 200),
    |  account_id TEXT NOT NULL CHECK (length(account_id) BETWEEN 1 AND 64),
    |  display_name TEXT NOT NULL CHECK (length(display_name) BETWEEN 1 AND 80),
    |  text TEXT NOT NULL CHECK (length(trim(text)) BETWEEN 1 AND 500),
    |  status TEXT NOT NULL CHECK (status IN ('draft', 'approved', 'sending', 'published', 'failed')),
    |  remote_comment_id TEXT,
    |  failure_reason TEXT,
    |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    |  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    |  UNIQUE (owner_id, platform, source_url)
    |)
    |""".stripMargin
  private val dueIndexSql =
    "CREATE INDEX IF NOT EXISTS research_mention_drafts_due_idx ON research_mention_drafts(id) WHERE status = 'approved'"
  def initialize(connection: Connection): IO[Unit] = IO.blocking {
    val statement = connection.createStatement()
    try
      statement.executeUpdate(createSql)
      statement.executeUpdate(dueIndexSql)
    finally statement.close()
  }.void
