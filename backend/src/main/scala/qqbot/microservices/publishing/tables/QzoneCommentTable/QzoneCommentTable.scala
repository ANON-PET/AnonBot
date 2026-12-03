package qqbot.microservices.publishing.tables.QzoneCommentTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.publishing.objects.*
import qqbot.shared.model.Timestamp
import java.sql.{Connection, ResultSet}

object QzoneCommentTable:
  private val columns =
    "id, owner_id, kind, target_uin, post_tid, parent_comment_id, parent_author_uin, content, scheduled_at, status, remote_comment_id, failure_reason, created_at"

  private val findSql = s"SELECT $columns FROM qzone_comment_drafts WHERE id = ? AND owner_id = ?"
  def find(connection: Connection, id: QzoneCommentDraftId, ownerId: UserId): IO[Option[QzoneCommentDraft]] = IO.blocking {
    val statement = connection.prepareStatement(findSql)
    try
      statement.setLong(1, id.value)
      statement.setLong(2, ownerId.value)
      val rows = statement.executeQuery()
      try if rows.next() then Some(read(rows)) else None
      finally rows.close()
    finally statement.close()
  }

  private val insertSql =
    s"""INSERT INTO qzone_comment_drafts
       |(owner_id, kind, target_uin, post_tid, parent_comment_id, parent_author_uin, content, scheduled_at, status)
       |VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'draft') RETURNING $columns""".stripMargin
  def insert(connection: Connection, ownerId: UserId, kind: QzoneCommentKind,
    target: OneBotUserId, postId: QzoneRemotePostId,
    parentId: Option[QzoneRemoteCommentId], parentAuthor: Option[OneBotUserId],
    content: QzoneCommentContent, scheduledAt: Timestamp): IO[QzoneCommentDraft] = IO.blocking {
    val statement = connection.prepareStatement(insertSql)
    try
      statement.setLong(1, ownerId.value)
      statement.setString(2, QzoneCommentKind.toString(kind))
      statement.setLong(3, target.value)
      statement.setString(4, postId.value)
      statement.setString(5, parentId.map(_.value).orNull)
      parentAuthor match
        case Some(value) => statement.setLong(6, value.value)
        case None => statement.setNull(6, java.sql.Types.BIGINT)
      statement.setString(7, content.value)
      statement.setTimestamp(8, java.sql.Timestamp.from(scheduledAt.value))
      val rows = statement.executeQuery()
      try
        if rows.next() then read(rows) else throw new IllegalStateException("Comment draft insert returned no row")
      finally rows.close()
    finally statement.close()
  }

  private val listSql = s"SELECT $columns FROM qzone_comment_drafts WHERE owner_id = ? ORDER BY created_at DESC, id DESC LIMIT 200"
  def list(connection: Connection, ownerId: UserId): IO[List[QzoneCommentDraft]] = IO.blocking {
    val statement = connection.prepareStatement(listSql)
    try
      statement.setLong(1, ownerId.value)
      val rows = statement.executeQuery()
      try Iterator.continually(rows.next()).takeWhile(identity).map(_ => read(rows)).toList
      finally rows.close()
    finally statement.close()
  }

  private val approveSql =
    s"UPDATE qzone_comment_drafts SET status = 'approved', updated_at = CURRENT_TIMESTAMP WHERE id = ? AND owner_id = ? AND status = 'draft' RETURNING $columns"
  def approve(connection: Connection, id: QzoneCommentDraftId, ownerId: UserId): IO[Option[QzoneCommentDraft]] = IO.blocking {
    val statement = connection.prepareStatement(approveSql)
    try
      statement.setLong(1, id.value)
      statement.setLong(2, ownerId.value)
      val rows = statement.executeQuery()
      try if rows.next() then Some(read(rows)) else None
      finally rows.close()
    finally statement.close()
  }

  private val deleteSql =
    "DELETE FROM qzone_comment_drafts WHERE id = ? AND owner_id = ? AND status IN ('draft', 'approved', 'failed')"
  def delete(connection: Connection, id: QzoneCommentDraftId, ownerId: UserId): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(deleteSql)
    try
      statement.setLong(1, id.value)
      statement.setLong(2, ownerId.value)
      statement.executeUpdate() == 1
    finally statement.close()
  }

  private val claimDueSql = s"""
    |UPDATE qzone_comment_drafts SET status = 'sending', updated_at = CURRENT_TIMESTAMP
    |WHERE id IN (SELECT id FROM qzone_comment_drafts WHERE status = 'approved' AND scheduled_at <= CURRENT_TIMESTAMP
    |ORDER BY scheduled_at, id LIMIT 5 FOR UPDATE SKIP LOCKED)
    |RETURNING $columns
    |""".stripMargin
  def claimDue(connection: Connection): IO[List[QzoneCommentDraft]] = IO.blocking {
    val statement = connection.prepareStatement(claimDueSql)
    try
      val rows = statement.executeQuery()
      try Iterator.continually(rows.next()).takeWhile(identity).map(_ => read(rows)).toList
      finally rows.close()
    finally statement.close()
  }

  private val markInterruptedSql =
    "UPDATE qzone_comment_drafts SET status = 'failed', failure_reason = '发送中断；先去 QQ 空间核对，避免重复评论', updated_at = CURRENT_TIMESTAMP WHERE status = 'sending' AND updated_at < CURRENT_TIMESTAMP - INTERVAL '5 minutes'"
  def markInterrupted(connection: Connection): IO[Int] = IO.blocking {
    val statement = connection.prepareStatement(markInterruptedSql)
    try statement.executeUpdate()
    finally statement.close()
  }

  private val markPublishedSql =
    "UPDATE qzone_comment_drafts SET status = 'published', remote_comment_id = ?, failure_reason = NULL, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND status = 'sending'"
  def markPublished(connection: Connection, id: QzoneCommentDraftId, remoteId: Option[QzoneRemoteCommentId]): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(markPublishedSql)
    try
      statement.setString(1, remoteId.map(_.value).orNull)
      statement.setLong(2, id.value)
      statement.executeUpdate() == 1
    finally statement.close()
  }

  private val markFailedSql =
    "UPDATE qzone_comment_drafts SET status = 'failed', failure_reason = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND status = 'sending'"
  def markFailed(connection: Connection, id: QzoneCommentDraftId, reason: String): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(markFailedSql)
    try
      statement.setString(1, reason.take(200))
      statement.setLong(2, id.value)
      statement.executeUpdate() == 1
    finally statement.close()
  }

  private def read(rows: ResultSet): QzoneCommentDraft = QzoneCommentDraft(
    id = QzoneCommentDraftId.fromLong(rows.getLong("id")).fold(error => throw new IllegalStateException(error), identity),
    ownerId = UserId.fromLong(rows.getLong("owner_id")).fold(error => throw new IllegalStateException(error), identity),
    kind = QzoneCommentKind.fromString(rows.getString("kind")).fold(error => throw new IllegalStateException(error), identity),
    targetUin = OneBotUserId.fromLong(rows.getLong("target_uin")).fold(error => throw new IllegalStateException(error), identity),
    postId = QzoneRemotePostId.fromString(rows.getString("post_tid")).fold(error => throw new IllegalStateException(error), identity),
    parentCommentId = Option(rows.getString("parent_comment_id")).map(raw => QzoneRemoteCommentId.fromString(raw).fold(error => throw new IllegalStateException(error), identity)),
    parentAuthorUin = Option(rows.getObject("parent_author_uin")).map(_ => OneBotUserId.fromLong(rows.getLong("parent_author_uin")).fold(error => throw new IllegalStateException(error), identity)),
    content = QzoneCommentContent.fromString(rows.getString("content")).fold(error => throw new IllegalStateException(error), identity),
    scheduledAt = Timestamp.fromInstant(rows.getTimestamp("scheduled_at").toInstant),
    status = QzoneCommentStatus.fromString(rows.getString("status")).fold(error => throw new IllegalStateException(error), identity),
    remoteCommentId = Option(rows.getString("remote_comment_id")).flatMap(raw => QzoneRemoteCommentId.fromString(raw).toOption),
    failureReason = Option(rows.getString("failure_reason")),
    createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant)
  )
