package qqbot.microservices.conversations.tables.BotMemoryTable

import cats.effect.IO

import java.sql.Connection

object BotMemoryTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS bot_memories (
      |  id BIGSERIAL PRIMARY KEY,
      |  bot_id BIGINT NOT NULL REFERENCES bots(id) ON DELETE CASCADE,
      |  source_conversation_id BIGINT
      |    REFERENCES conversations(id) ON DELETE CASCADE,
      |  source TEXT NOT NULL CHECK (source IN ('conversation_summary')),
      |  scope TEXT NOT NULL CHECK (scope IN ('bot')),
      |  visibility TEXT NOT NULL CHECK (
      |    visibility IN ('owner_and_model', 'owner_only')
      |  ),
      |  content TEXT NOT NULL CHECK (length(trim(content)) BETWEEN 1 AND 2000),
      |  covered_through_message_id BIGINT
      |    REFERENCES chat_messages(id) ON DELETE SET NULL,
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  UNIQUE (source_conversation_id, covered_through_message_id)
      |)
      |""".stripMargin

  private val createBotIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS bot_memories_bot_created_idx
      |ON bot_memories(bot_id, created_at DESC, id DESC)
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(createBotIndexSql)
      finally statement.close()
    }.void
