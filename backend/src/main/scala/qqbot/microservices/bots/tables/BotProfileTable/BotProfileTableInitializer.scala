package qqbot.microservices.bots.tables.BotProfileTable

import cats.effect.IO

import java.sql.Connection

object BotProfileTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS bots (
      |  id BIGSERIAL PRIMARY KEY,
      |  owner_id BIGINT NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
      |  template_id BIGINT REFERENCES bot_templates(id) ON DELETE SET NULL,
      |  name TEXT NOT NULL,
      |  avatar_url TEXT,
      |  persona_background TEXT NOT NULL,
      |  persona_personality TEXT NOT NULL,
      |  persona_speaking_style TEXT NOT NULL,
      |  persona_group_role TEXT NOT NULL,
      |  persona_system_prompt TEXT NOT NULL,
      |  status TEXT NOT NULL CHECK (
      |    status IN ('draft', 'ready', 'running', 'stopped', 'failed')
      |  ),
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  UNIQUE (owner_id, name),
      |  CHECK (length(trim(name)) BETWEEN 1 AND 80)
      |)
      |""".stripMargin

  private val createOwnerIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS bots_owner_id_idx
      |ON bots(owner_id)
      |""".stripMargin

  private val ensureDomainConstraintsSql =
    """
      |DO $$
      |BEGIN
      |  IF NOT EXISTS (
      |    SELECT 1
      |    FROM pg_constraint
      |    WHERE conname = 'bots_persona_lengths_check'
      |      AND conrelid = 'bots'::regclass
      |  ) THEN
      |    ALTER TABLE bots
      |      ADD CONSTRAINT bots_persona_lengths_check CHECK (
      |        length(persona_background) <= 1000 AND
      |        length(persona_personality) <= 1000 AND
      |        length(persona_speaking_style) <= 1000 AND
      |        length(persona_group_role) <= 1000 AND
      |        length(persona_system_prompt) <= 4000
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
        statement.executeUpdate(ensureDomainConstraintsSql)
        statement.executeUpdate(createOwnerIndexSql)
      finally statement.close()
    }.void
