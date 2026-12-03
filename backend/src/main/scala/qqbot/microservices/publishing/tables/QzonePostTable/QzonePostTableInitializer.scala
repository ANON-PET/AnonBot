package qqbot.microservices.publishing.tables.QzonePostTable

import cats.effect.IO

import java.sql.Connection

object QzonePostTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS qzone_posts (
      |  id BIGSERIAL PRIMARY KEY,
      |  owner_id BIGINT NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
      |  content TEXT NOT NULL CHECK (length(trim(content)) BETWEEN 1 AND 2000),
      |  visibility TEXT NOT NULL CHECK (visibility IN ('everyone', 'friends', 'only_me')),
      |  scheduled_at TIMESTAMPTZ NOT NULL,
      |  status TEXT NOT NULL CHECK (status IN ('draft', 'approved', 'sending', 'published', 'failed')),
      |  remote_tid TEXT UNIQUE,
      |  failure_reason TEXT,
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  CHECK (status <> 'published' OR remote_tid IS NOT NULL)
      |)
      |""".stripMargin

  private val createDueIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS qzone_posts_due_idx
      |ON qzone_posts(scheduled_at, id) WHERE status = 'approved'
      |""".stripMargin

  private val createOwnerIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS qzone_posts_owner_idx
      |ON qzone_posts(owner_id, created_at DESC)
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(createDueIndexSql)
        statement.executeUpdate(createOwnerIndexSql)
      finally statement.close()
    }.void
