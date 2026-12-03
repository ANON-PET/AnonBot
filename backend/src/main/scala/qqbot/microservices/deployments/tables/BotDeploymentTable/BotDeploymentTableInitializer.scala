package qqbot.microservices.deployments.tables.BotDeploymentTable

import cats.effect.IO

import java.sql.Connection

object BotDeploymentTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS bot_deployments (
      |  id BIGSERIAL PRIMARY KEY,
      |  bot_id BIGINT NOT NULL REFERENCES bots(id) ON DELETE CASCADE,
      |  platform TEXT NOT NULL CHECK (
      |    platform IN ('qq_official_bot', 'onebot_v11', 'web_sandbox')
      |  ),
      |  external_bot_id TEXT,
      |  authorized_requester_id BIGINT CHECK (
      |    authorized_requester_id IS NULL OR authorized_requester_id > 0
      |  ),
      |  status TEXT NOT NULL CHECK (
      |    status IN ('pending', 'starting', 'running', 'stopped', 'failed')
      |  ),
      |  last_error TEXT,
      |  connector_token_hash TEXT,
      |  last_connected_at TIMESTAMPTZ,
      |  last_disconnected_at TIMESTAMPTZ,
      |  last_event_at TIMESTAMPTZ,
      |  connection_attempts INTEGER NOT NULL DEFAULT 0 CHECK (
      |    connection_attempts >= 0
      |  ),
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  UNIQUE (bot_id, platform),
      |  UNIQUE (platform, external_bot_id),
      |  CHECK (
      |    external_bot_id IS NULL OR
      |    length(trim(external_bot_id)) BETWEEN 1 AND 200
      |  ),
      |  CHECK (
      |    last_error IS NULL OR length(trim(last_error)) BETWEEN 1 AND 2000
      |  )
      |)
      |""".stripMargin

  private val addConnectionObservationColumnsSql =
    """
      |ALTER TABLE bot_deployments
      |  ADD COLUMN IF NOT EXISTS last_connected_at TIMESTAMPTZ,
      |  ADD COLUMN IF NOT EXISTS last_disconnected_at TIMESTAMPTZ,
      |  ADD COLUMN IF NOT EXISTS last_event_at TIMESTAMPTZ,
      |  ADD COLUMN IF NOT EXISTS connection_attempts INTEGER NOT NULL
      |    DEFAULT 0 CHECK (connection_attempts >= 0)
      |""".stripMargin

  private val addConnectorTokenHashColumnSql =
    """
      |ALTER TABLE bot_deployments
      |ADD COLUMN IF NOT EXISTS connector_token_hash TEXT
      |""".stripMargin

  private val addAuthorizedRequesterColumnSql =
    """
      |ALTER TABLE bot_deployments
      |ADD COLUMN IF NOT EXISTS authorized_requester_id BIGINT CHECK (
      |  authorized_requester_id IS NULL OR authorized_requester_id > 0
      |)
      |""".stripMargin

  private val createConnectorTokenHashIndexSql =
    """
      |CREATE UNIQUE INDEX IF NOT EXISTS bot_deployments_connector_token_hash_idx
      |ON bot_deployments(connector_token_hash)
      |WHERE connector_token_hash IS NOT NULL
      |""".stripMargin

  private val createBotIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS bot_deployments_bot_id_idx
      |ON bot_deployments(bot_id)
      |""".stripMargin

  private val ensurePlatformBindingConstraintSql =
    """
      |DO $$
      |BEGIN
      |  IF NOT EXISTS (
      |    SELECT 1
      |    FROM pg_constraint
      |    WHERE conname = 'bot_deployments_platform_binding_check'
      |      AND conrelid = 'bot_deployments'::regclass
      |  ) THEN
      |    ALTER TABLE bot_deployments
      |      ADD CONSTRAINT bot_deployments_platform_binding_check CHECK (
      |        (platform = 'web_sandbox' AND external_bot_id IS NULL) OR
      |        (
      |          platform IN ('qq_official_bot', 'onebot_v11') AND
      |          external_bot_id IS NOT NULL
      |        )
      |      );
      |  END IF;
      |END
      |$$;
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(addConnectorTokenHashColumnSql)
        statement.executeUpdate(addAuthorizedRequesterColumnSql)
        statement.executeUpdate(addConnectionObservationColumnsSql)
        statement.executeUpdate(createConnectorTokenHashIndexSql)
        statement.executeUpdate(ensurePlatformBindingConstraintSql)
        statement.executeUpdate(createBotIndexSql)
      finally statement.close()
    }.void
