package qqbot.microservices.publishing.tables.QzoneCommentTable

import cats.effect.IO
import java.sql.Connection

object QzoneCommentTableInitializer:
  private val createSql =
    """
      |CREATE TABLE IF NOT EXISTS qzone_comment_drafts (
      |  id BIGSERIAL PRIMARY KEY,
      |  owner_id BIGINT NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
      |  kind TEXT NOT NULL CHECK (kind IN ('own_reply', 'allowed_comment', 'allowed_reply')),
      |  target_uin BIGINT NOT NULL CHECK (target_uin > 0),
      |  post_tid TEXT NOT NULL CHECK (length(post_tid) BETWEEN 1 AND 100),
      |  parent_comment_id TEXT,
      |  parent_author_uin BIGINT CHECK (parent_author_uin > 0),
      |  content TEXT NOT NULL CHECK (length(trim(content)) BETWEEN 1 AND 1000),
      |  scheduled_at TIMESTAMPTZ NOT NULL,
      |  status TEXT NOT NULL CHECK (status IN ('draft', 'approved', 'sending', 'published', 'failed')),
      |  remote_comment_id TEXT,
      |  failure_reason TEXT,
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  CHECK ((parent_comment_id IS NULL) = (parent_author_uin IS NULL)),
      |  CHECK ((kind = 'allowed_comment') = (parent_comment_id IS NULL))
      |)
      |""".stripMargin
  private val dueIndexSql =
    "CREATE INDEX IF NOT EXISTS qzone_comment_drafts_due_idx ON qzone_comment_drafts(scheduled_at, id) WHERE status = 'approved'"
  private val ownerIndexSql =
    "CREATE INDEX IF NOT EXISTS qzone_comment_drafts_owner_idx ON qzone_comment_drafts(owner_id, created_at DESC)"
  def initialize(connection: Connection): IO[Unit] = IO.blocking {
    val statement = connection.createStatement()
    try
      statement.executeUpdate(createSql)
      statement.executeUpdate(dueIndexSql)
      statement.executeUpdate(ownerIndexSql)
    finally statement.close()
  }.void
