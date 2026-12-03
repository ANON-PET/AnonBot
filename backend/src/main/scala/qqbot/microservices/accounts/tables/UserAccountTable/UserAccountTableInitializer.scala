package qqbot.microservices.accounts.tables.UserAccountTable

import cats.effect.IO

import java.sql.Connection

object UserAccountTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS user_accounts (
      |  id BIGSERIAL PRIMARY KEY,
      |  username TEXT NOT NULL UNIQUE,
      |  display_name TEXT NOT NULL,
      |  role TEXT NOT NULL CHECK (role IN ('creator', 'admin')),
      |  password_salt TEXT,
      |  password_hash TEXT,
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  CHECK (length(trim(username)) BETWEEN 3 AND 40),
      |  CHECK (username = lower(username)),
      |  CHECK (username ~ '^[a-z0-9_]+$'),
      |  CHECK (length(trim(display_name)) BETWEEN 1 AND 80)
      |)
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(addPasswordSaltSql)
        statement.executeUpdate(addPasswordHashSql)
        statement.executeUpdate(addPasswordColumnsConstraintSql)
      finally statement.close()
    }.void

  private val addPasswordSaltSql =
    "ALTER TABLE user_accounts ADD COLUMN IF NOT EXISTS password_salt TEXT"

  private val addPasswordHashSql =
    "ALTER TABLE user_accounts ADD COLUMN IF NOT EXISTS password_hash TEXT"

  private val addPasswordColumnsConstraintSql =
    """
      |DO $$
      |BEGIN
      |  IF NOT EXISTS (
      |    SELECT 1 FROM pg_constraint
      |    WHERE conname = 'user_accounts_password_columns_check'
      |  ) THEN
      |    ALTER TABLE user_accounts
      |    ADD CONSTRAINT user_accounts_password_columns_check CHECK (
      |      (password_salt IS NULL AND password_hash IS NULL)
      |      OR
      |      (length(password_salt) = 24 AND length(password_hash) = 44)
      |    );
      |  END IF;
      |END
      |$$
      |""".stripMargin
