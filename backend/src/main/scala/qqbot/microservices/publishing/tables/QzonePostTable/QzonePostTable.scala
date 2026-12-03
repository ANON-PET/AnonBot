package qqbot.microservices.publishing.tables.QzonePostTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.publishing.objects.*
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet}

object QzonePostTable:
  private val columns =
    "id, owner_id, content, visibility, scheduled_at, status, remote_tid, failure_reason, created_at"

  private val insertSql =
    s"""
       |INSERT INTO qzone_posts(owner_id, content, visibility, scheduled_at, status)
       |VALUES (?, ?, ?, ?, 'draft')
       |RETURNING $columns
       |""".stripMargin

  def insert(
    connection: Connection,
    ownerId: UserId,
    content: QzonePostContent,
    visibility: QzoneVisibility,
    scheduledAt: Timestamp
  ): IO[QzonePostDraft] =
    IO.blocking {
      val statement = connection.prepareStatement(insertSql)
      try
        statement.setLong(1, ownerId.value)
        statement.setString(2, content.value)
        statement.setString(3, QzoneVisibility.toString(visibility))
        statement.setTimestamp(4, java.sql.Timestamp.from(scheduledAt.value))
        val rows = statement.executeQuery()
        try
          if rows.next() then readPost(rows)
          else throw new IllegalStateException("QQ space insert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val listByOwnerSql =
    s"SELECT $columns FROM qzone_posts WHERE owner_id = ? ORDER BY created_at DESC, id DESC"

  def listByOwner(connection: Connection, ownerId: UserId): IO[List[QzonePostDraft]] =
    IO.blocking {
      val statement = connection.prepareStatement(listByOwnerSql)
      try
        statement.setLong(1, ownerId.value)
        val rows = statement.executeQuery()
        try Iterator.continually(rows.next()).takeWhile(identity).map(_ => readPost(rows)).toList
        finally rows.close()
      finally statement.close()
    }

  private val approveSql =
    s"""
       |UPDATE qzone_posts SET status = 'approved', updated_at = CURRENT_TIMESTAMP
       |WHERE id = ? AND owner_id = ? AND status = 'draft'
       |RETURNING $columns
       |""".stripMargin

  def approve(
    connection: Connection,
    id: QzonePostId,
    ownerId: UserId
  ): IO[Option[QzonePostDraft]] =
    IO.blocking {
      val statement = connection.prepareStatement(approveSql)
      try
        statement.setLong(1, id.value)
        statement.setLong(2, ownerId.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readPost(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val deleteUnpublishedSql =
    "DELETE FROM qzone_posts WHERE id = ? AND owner_id = ? AND status IN ('draft', 'approved', 'failed')"

  def deleteUnpublished(
    connection: Connection,
    id: QzonePostId,
    ownerId: UserId
  ): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(deleteUnpublishedSql)
      try
        statement.setLong(1, id.value)
        statement.setLong(2, ownerId.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private val claimDueSql =
    s"""
       |UPDATE qzone_posts SET status = 'sending', updated_at = CURRENT_TIMESTAMP
       |WHERE id IN (
       |  SELECT id FROM qzone_posts
       |  WHERE status = 'approved' AND scheduled_at <= CURRENT_TIMESTAMP
       |  ORDER BY scheduled_at, id
       |  LIMIT 5 FOR UPDATE SKIP LOCKED
       |)
       |RETURNING $columns
       |""".stripMargin

  def claimDue(connection: Connection): IO[List[QzonePostDraft]] =
    IO.blocking {
      val statement = connection.prepareStatement(claimDueSql)
      try
        val rows = statement.executeQuery()
        try Iterator.continually(rows.next()).takeWhile(identity).map(_ => readPost(rows)).toList
        finally rows.close()
      finally statement.close()
    }

  private val markInterruptedSql =
    """
      |UPDATE qzone_posts SET status = 'failed',
      |  failure_reason = '发送中断；请先在 QQ 空间核对，避免重复发送',
      |  updated_at = CURRENT_TIMESTAMP
      |WHERE status = 'sending' AND updated_at < CURRENT_TIMESTAMP - INTERVAL '5 minutes'
      |""".stripMargin

  def markInterrupted(connection: Connection): IO[Int] =
    IO.blocking {
      val statement = connection.prepareStatement(markInterruptedSql)
      try statement.executeUpdate()
      finally statement.close()
    }

  private val markPublishedSql =
    """
      |UPDATE qzone_posts SET status = 'published', remote_tid = ?,
      |  failure_reason = NULL, updated_at = CURRENT_TIMESTAMP
      |WHERE id = ? AND status = 'sending'
      |""".stripMargin

  def markPublished(
    connection: Connection,
    id: QzonePostId,
    remoteTid: QzoneRemotePostId
  ): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(markPublishedSql)
      try
        statement.setString(1, remoteTid.value)
        statement.setLong(2, id.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private val markFailedSql =
    """
      |UPDATE qzone_posts SET status = 'failed', failure_reason = ?,
      |  updated_at = CURRENT_TIMESTAMP
      |WHERE id = ? AND status = 'sending'
      |""".stripMargin

  def markFailed(
    connection: Connection,
    id: QzonePostId,
    reason: String
  ): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(markFailedSql)
      try
        statement.setString(1, reason.take(200))
        statement.setLong(2, id.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private def readPost(rows: ResultSet): QzonePostDraft =
    QzonePostDraft(
      id = readLong("id", rows.getLong("id"))(QzonePostId.fromLong),
      ownerId = readLong("owner_id", rows.getLong("owner_id"))(UserId.fromLong),
      content = readText("content", rows.getString("content"))(QzonePostContent.fromString),
      visibility = readText("visibility", rows.getString("visibility"))(QzoneVisibility.fromString),
      scheduledAt = Timestamp.fromInstant(rows.getTimestamp("scheduled_at").toInstant),
      status = readText("status", rows.getString("status"))(QzonePostStatus.fromString),
      remoteTid = Option(rows.getString("remote_tid")).map(
        readText("remote_tid", _)(QzoneRemotePostId.fromString)
      ),
      failureReason = Option(rows.getString("failure_reason")),
      createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant)
    )

  private def readText[A](name: String, raw: String)(parse: String => Either[String, A]): A =
    parse(raw).fold(error => throw new IllegalStateException(s"Invalid $name: $error"), identity)

  private def readLong[A](name: String, raw: Long)(parse: Long => Either[String, A]): A =
    parse(raw).fold(error => throw new IllegalStateException(s"Invalid $name: $error"), identity)
