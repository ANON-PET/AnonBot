package qqbot.microservices.research.tables.ResearchItemTable

import cats.effect.IO

import java.sql.Connection

object ResearchItemTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS research_items (
      |  id BIGSERIAL PRIMARY KEY,
      |  owner_id BIGINT NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
      |  platform TEXT NOT NULL CHECK (
      |    platform IN ('bilibili', 'heybox', 'douyin')
      |  ),
      |  source_url TEXT NOT NULL CHECK (
      |    length(trim(source_url)) BETWEEN 1 AND 2048
      |  ),
      |  title TEXT NOT NULL CHECK (
      |    length(trim(title)) BETWEEN 1 AND 200
      |  ),
      |  summary TEXT NOT NULL CHECK (
      |    length(trim(summary)) BETWEEN 1 AND 4000
      |  ),
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  UNIQUE (owner_id, source_url)
      |)
      |""".stripMargin

  private val createOwnerIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS research_items_owner_created_idx
      |ON research_items(owner_id, created_at DESC)
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(createOwnerIndexSql)
      finally statement.close()
    }.void
