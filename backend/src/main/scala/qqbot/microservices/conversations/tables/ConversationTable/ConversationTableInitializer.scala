package qqbot.microservices.conversations.tables.ConversationTable

import cats.effect.IO

import java.sql.Connection

object ConversationTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS conversations (
      |  id BIGSERIAL PRIMARY KEY,
      |  bot_id BIGINT NOT NULL REFERENCES bots(id) ON DELETE CASCADE,
      |  deployment_id BIGINT REFERENCES bot_deployments(id) ON DELETE SET NULL,
      |  external_chat_id TEXT,
      |  channel TEXT NOT NULL CHECK (
      |    channel IN ('web_sandbox', 'qq_group', 'qq_private')
      |  ),
      |  title TEXT NOT NULL CHECK (length(trim(title)) BETWEEN 1 AND 120),
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  last_message_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  CHECK (
      |    external_chat_id IS NULL OR
      |    length(trim(external_chat_id)) BETWEEN 1 AND 200
      |  )
      |)
      |""".stripMargin

  private val removeLegacyExternalChatConstraintSql =
    """
      |ALTER TABLE conversations
      |DROP CONSTRAINT IF EXISTS conversations_channel_external_chat_id_key
      |""".stripMargin

  private val createBotIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS conversations_bot_id_idx
      |ON conversations(bot_id)
      |""".stripMargin

  private val createDeploymentIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS conversations_deployment_id_idx
      |ON conversations(deployment_id)
      |""".stripMargin

  private val createWebSandboxUniqueIndexSql =
    """
      |CREATE UNIQUE INDEX IF NOT EXISTS conversations_web_sandbox_bot_idx
      |ON conversations(bot_id)
      |WHERE channel = 'web_sandbox'
      |""".stripMargin

  private val createQQPrivateUniqueIndexSql =
    """
      |CREATE UNIQUE INDEX IF NOT EXISTS conversations_qq_private_external_idx
      |ON conversations(deployment_id, external_chat_id)
      |WHERE channel = 'qq_private'
      |""".stripMargin

  private val createQQGroupUniqueIndexSql =
    """
      |CREATE UNIQUE INDEX IF NOT EXISTS conversations_qq_group_external_idx
      |ON conversations(deployment_id, external_chat_id)
      |WHERE channel = 'qq_group'
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(removeLegacyExternalChatConstraintSql)
        statement.executeUpdate(createBotIndexSql)
        statement.executeUpdate(createDeploymentIndexSql)
        statement.executeUpdate(createWebSandboxUniqueIndexSql)
        statement.executeUpdate(createQQPrivateUniqueIndexSql)
        statement.executeUpdate(createQQGroupUniqueIndexSql)
      finally statement.close()
    }.void
