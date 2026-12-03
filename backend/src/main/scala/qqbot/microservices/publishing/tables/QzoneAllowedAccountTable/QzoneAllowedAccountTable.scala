package qqbot.microservices.publishing.tables.QzoneAllowedAccountTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import java.sql.Connection

object QzoneAllowedAccountTable:
  private val addSql =
    "INSERT INTO qzone_allowed_accounts(owner_id, target_uin) VALUES (?, ?) ON CONFLICT (owner_id, target_uin) DO NOTHING"
  def add(connection: Connection, ownerId: UserId, target: OneBotUserId): IO[Unit] = IO.blocking {
    val statement = connection.prepareStatement(addSql)
    try
      statement.setLong(1, ownerId.value)
      statement.setLong(2, target.value)
      statement.executeUpdate()
    finally statement.close()
  }.void

  private val listSql = "SELECT target_uin FROM qzone_allowed_accounts WHERE owner_id = ? ORDER BY target_uin"
  def list(connection: Connection, ownerId: UserId): IO[List[OneBotUserId]] = IO.blocking {
    val statement = connection.prepareStatement(listSql)
    try
      statement.setLong(1, ownerId.value)
      val rows = statement.executeQuery()
      try Iterator.continually(rows.next()).takeWhile(identity).map(_ =>
        OneBotUserId.fromLong(rows.getLong("target_uin"))
          .fold(error => throw new IllegalStateException(error), identity)
      ).toList
      finally rows.close()
    finally statement.close()
  }

  private val containsSql =
    "SELECT EXISTS(SELECT 1 FROM qzone_allowed_accounts WHERE owner_id = ? AND target_uin = ?)"
  def contains(connection: Connection, ownerId: UserId, target: OneBotUserId): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(containsSql)
    try
      statement.setLong(1, ownerId.value)
      statement.setLong(2, target.value)
      val rows = statement.executeQuery()
      try rows.next() && rows.getBoolean(1)
      finally rows.close()
    finally statement.close()
  }

  private val removeSql = "DELETE FROM qzone_allowed_accounts WHERE owner_id = ? AND target_uin = ?"
  def remove(connection: Connection, ownerId: UserId, target: OneBotUserId): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(removeSql)
    try
      statement.setLong(1, ownerId.value)
      statement.setLong(2, target.value)
      statement.executeUpdate() == 1
    finally statement.close()
  }
