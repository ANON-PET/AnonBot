package qqbot.microservices.skills.tables.BotSkillTable

import cats.effect.IO

import java.sql.Connection

object BotSkillTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS bot_skills (
      |  id BIGSERIAL PRIMARY KEY,
      |  bot_id BIGINT NOT NULL REFERENCES bots(id) ON DELETE CASCADE,
      |  name TEXT NOT NULL,
      |  skill_type TEXT NOT NULL CHECK (
      |    skill_type IN (
      |      'question_answer', 'reminder', 'poll', 'group_game', 'daily_summary'
      |    )
      |  ),
      |  instructions TEXT NOT NULL,
      |  enabled BOOLEAN NOT NULL DEFAULT TRUE,
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  UNIQUE (bot_id, name),
      |  CHECK (length(trim(name)) BETWEEN 1 AND 80),
      |  CHECK (length(trim(instructions)) BETWEEN 1 AND 4000)
      |)
      |""".stripMargin

  private val createBotIndexSql =
    """
      |CREATE INDEX IF NOT EXISTS bot_skills_bot_id_idx
      |ON bot_skills(bot_id)
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(createBotIndexSql)
      finally statement.close()
    }.void
