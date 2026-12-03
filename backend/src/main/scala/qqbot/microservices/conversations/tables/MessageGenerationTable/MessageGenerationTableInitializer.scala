package qqbot.microservices.conversations.tables.MessageGenerationTable

import cats.effect.IO

import java.sql.Connection

object MessageGenerationTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS message_generations (
      |  id BIGSERIAL PRIMARY KEY,
      |  conversation_id BIGINT NOT NULL
      |    REFERENCES conversations(id) ON DELETE CASCADE,
      |  user_message_id BIGINT NOT NULL UNIQUE
      |    REFERENCES chat_messages(id) ON DELETE CASCADE,
      |  assistant_message_id BIGINT UNIQUE
      |    REFERENCES chat_messages(id) ON DELETE SET NULL,
      |  client_request_id UUID NOT NULL UNIQUE,
      |  status TEXT NOT NULL CHECK (
      |    status IN ('pending', 'generating', 'completed', 'failed')
      |  ),
      |  provider TEXT CHECK (provider IN ('deepseek', 'ollama')),
      |  model_name TEXT,
      |  failure_code TEXT CHECK (
      |    failure_code IS NULL OR failure_code IN (
      |      'provider_unavailable', 'timeout', 'rate_limited',
      |      'invalid_api_key', 'insufficient_balance',
      |      'request_rejected', 'invalid_response'
      |    )
      |  ),
      |  failure_message TEXT,
      |  failure_retryable BOOLEAN NOT NULL DEFAULT FALSE,
      |  attempts INTEGER NOT NULL DEFAULT 0 CHECK (attempts BETWEEN 0 AND 3),
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  CHECK (model_name IS NULL OR length(trim(model_name)) BETWEEN 1 AND 120),
      |  CHECK (failure_message IS NULL OR length(trim(failure_message)) BETWEEN 1 AND 500),
      |  CHECK (
      |    (status = 'completed' AND assistant_message_id IS NOT NULL
      |      AND provider IS NOT NULL AND model_name IS NOT NULL
      |      AND failure_code IS NULL AND failure_message IS NULL)
      |    OR
      |    (status = 'failed' AND assistant_message_id IS NULL
      |      AND provider IS NOT NULL AND model_name IS NOT NULL
      |      AND failure_code IS NOT NULL AND failure_message IS NOT NULL)
      |    OR
      |    (status IN ('pending', 'generating') AND assistant_message_id IS NULL)
      |  )
      |)
      |""".stripMargin

  private val ensureFailureCodeConstraintSql =
    """
      |DO $$
      |BEGIN
      |  IF EXISTS (
      |    SELECT 1
      |    FROM pg_constraint
      |    WHERE conname = 'message_generations_failure_code_check'
      |      AND conrelid = 'message_generations'::regclass
      |      AND pg_get_constraintdef(oid) NOT LIKE '%invalid_api_key%'
      |  ) THEN
      |    ALTER TABLE message_generations
      |      DROP CONSTRAINT message_generations_failure_code_check;
      |    ALTER TABLE message_generations
      |      ADD CONSTRAINT message_generations_failure_code_check CHECK (
      |        failure_code IS NULL OR failure_code IN (
      |          'provider_unavailable', 'timeout', 'rate_limited',
      |          'invalid_api_key', 'insufficient_balance',
      |          'request_rejected', 'invalid_response'
      |        )
      |      );
      |  END IF;
      |END
      |$$;
      |""".stripMargin

  private val createConversationIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS message_generations_conversation_idx
      |ON message_generations(conversation_id, created_at, id)
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(ensureFailureCodeConstraintSql)
        statement.executeUpdate(createConversationIndexSql)
      finally statement.close()
    }.void
