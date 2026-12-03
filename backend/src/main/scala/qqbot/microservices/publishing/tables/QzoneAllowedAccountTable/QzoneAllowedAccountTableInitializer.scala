package qqbot.microservices.publishing.tables.QzoneAllowedAccountTable

import cats.effect.IO
import java.sql.Connection

object QzoneAllowedAccountTableInitializer:
  private val createSql =
    """
      |CREATE TABLE IF NOT EXISTS qzone_allowed_accounts (
      |  id BIGSERIAL PRIMARY KEY,
      |  owner_id BIGINT NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
      |  target_uin BIGINT NOT NULL CHECK (target_uin > 0),
      |  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
      |  UNIQUE (owner_id, target_uin)
      |)
      |""".stripMargin
  def initialize(connection: Connection): IO[Unit] = IO.blocking {
    val statement = connection.createStatement()
    try statement.executeUpdate(createSql)
    finally statement.close()
  }.void
