package qqbot.microservices.conversations.tables.ChatMessageTable

import cats.effect.IO

import java.sql.Connection

object ChatMessageTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS chat_messages (
      |  id BIGSERIAL PRIMARY KEY,
      |  conversation_id BIGINT NOT NULL
      |    REFERENCES conversations(id) ON DELETE CASCADE,
      |  role TEXT NOT NULL CHECK (role IN ('user', 'bot', 'system')),
      |  content TEXT NOT NULL CHECK (
      |    length(trim(content)) BETWEEN 1 AND 8000
      |  ),
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
      |)
      |""".stripMargin

  private val createConversationIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS chat_messages_conversation_order_idx
      |ON chat_messages(conversation_id, created_at, id)
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(createConversationIndexSql)
      finally statement.close()
    }.void
