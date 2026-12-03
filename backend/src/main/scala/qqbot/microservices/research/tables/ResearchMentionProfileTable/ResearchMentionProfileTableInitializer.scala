package qqbot.microservices.research.tables.ResearchMentionProfileTable

import cats.effect.IO
import java.sql.Connection

object ResearchMentionProfileTableInitializer:
  private val createSql = """
    |CREATE TABLE IF NOT EXISTS research_mention_profiles (
    |  id BIGSERIAL PRIMARY KEY,
    |  owner_id BIGINT NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    |  platform TEXT NOT NULL CHECK (platform IN ('bilibili', 'heybox')),
    |  account_id TEXT NOT NULL CHECK (length(account_id) BETWEEN 1 AND 64),
    |  display_name TEXT NOT NULL CHECK (length(display_name) BETWEEN 1 AND 80),
    |  UNIQUE (owner_id, platform)
    |)
    |""".stripMargin
  def initialize(connection: Connection): IO[Unit] = IO.blocking {
    val statement = connection.createStatement()
    try statement.executeUpdate(createSql)
    finally statement.close()
  }.void
