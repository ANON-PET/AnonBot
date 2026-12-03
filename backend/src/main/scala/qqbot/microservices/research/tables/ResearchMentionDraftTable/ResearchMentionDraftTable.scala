package qqbot.microservices.research.tables.ResearchMentionDraftTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.*
import qqbot.shared.model.Timestamp
import java.sql.{Connection, ResultSet}

object ResearchMentionDraftTable:
  private val columns =
    "id, owner_id, platform, source_url, title, account_id, display_name, text, status, remote_comment_id, failure_reason, created_at"
  private val findSql = s"SELECT $columns FROM research_mention_drafts WHERE id = ? AND owner_id = ?"
  def find(connection: Connection, id: ResearchMentionDraftId, ownerId: UserId): IO[Option[ResearchMentionDraft]] = IO.blocking {
    val statement = connection.prepareStatement(findSql)
    try
      statement.setLong(1, id.value)
      statement.setLong(2, ownerId.value)
      val rows = statement.executeQuery()
      try if rows.next() then Some(read(rows)) else None
      finally rows.close()
    finally statement.close()
  }
  private val insertSql = s"""
    |INSERT INTO research_mention_drafts(owner_id, platform, source_url, title, account_id, display_name, text, status)
    |VALUES (?, ?, ?, ?, ?, ?, ?, 'draft')
    |ON CONFLICT(owner_id, platform, source_url) DO NOTHING
    |RETURNING $columns
    |""".stripMargin
  def insertIfAbsent(connection: Connection, ownerId: UserId, source: InspectedResearchSource,
    profile: ResearchMentionProfile, text: ResearchMentionText): IO[Option[ResearchMentionDraft]] = IO.blocking {
    val statement = connection.prepareStatement(insertSql)
    try
      statement.setLong(1, ownerId.value)
      statement.setString(2, ResearchPlatform.toString(source.platform))
      statement.setString(3, source.sourceUrl.value)
      statement.setString(4, source.title.value)
      statement.setString(5, profile.accountId.value)
      statement.setString(6, profile.displayName.value)
      statement.setString(7, text.value)
      val rows = statement.executeQuery()
      try if rows.next() then Some(read(rows)) else None
      finally rows.close()
    finally statement.close()
  }

  private val listSql = s"SELECT $columns FROM research_mention_drafts WHERE owner_id = ? ORDER BY created_at DESC, id DESC LIMIT 200"
  def list(connection: Connection, ownerId: UserId): IO[List[ResearchMentionDraft]] = IO.blocking {
    val statement = connection.prepareStatement(listSql)
    try
      statement.setLong(1, ownerId.value)
      val rows = statement.executeQuery()
      try Iterator.continually(rows.next()).takeWhile(identity).map(_ => read(rows)).toList
      finally rows.close()
    finally statement.close()
  }

  private val approveSql = s"UPDATE research_mention_drafts SET status = 'approved', updated_at = CURRENT_TIMESTAMP WHERE id = ? AND owner_id = ? AND status = 'draft' RETURNING $columns"

  private val updateTextSql = s"UPDATE research_mention_drafts SET text = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND owner_id = ? AND status = 'draft' RETURNING $columns"
  def updateText(connection: Connection, id: ResearchMentionDraftId, ownerId: UserId,
    text: ResearchMentionText): IO[Option[ResearchMentionDraft]] = IO.blocking {
    val statement = connection.prepareStatement(updateTextSql)
    try
      statement.setString(1, text.value)
      statement.setLong(2, id.value)
      statement.setLong(3, ownerId.value)
      val rows = statement.executeQuery()
      try if rows.next() then Some(read(rows)) else None
      finally rows.close()
    finally statement.close()
  }
  def approve(connection: Connection, id: ResearchMentionDraftId, ownerId: UserId): IO[Option[ResearchMentionDraft]] = IO.blocking {
    val statement = connection.prepareStatement(approveSql)
    try
      statement.setLong(1, id.value)
      statement.setLong(2, ownerId.value)
      val rows = statement.executeQuery()
      try if rows.next() then Some(read(rows)) else None
      finally rows.close()
    finally statement.close()
  }

  private val deleteSql = "DELETE FROM research_mention_drafts WHERE id = ? AND owner_id = ? AND status IN ('draft', 'approved', 'failed')"
  def delete(connection: Connection, id: ResearchMentionDraftId, ownerId: UserId): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(deleteSql)
    try
      statement.setLong(1, id.value)
      statement.setLong(2, ownerId.value)
      statement.executeUpdate() == 1
    finally statement.close()
  }

  private val claimSql = s"""
    |UPDATE research_mention_drafts SET status = 'sending', updated_at = CURRENT_TIMESTAMP
    |WHERE id IN (SELECT id FROM research_mention_drafts WHERE status = 'approved' AND platform = ?
    |ORDER BY id LIMIT 3 FOR UPDATE SKIP LOCKED) RETURNING $columns
    |""".stripMargin
  def claim(connection: Connection, platform: ResearchPlatform): IO[List[ResearchMentionDraft]] = IO.blocking {
    val statement = connection.prepareStatement(claimSql)
    try
      statement.setString(1, ResearchPlatform.toString(platform))
      val rows = statement.executeQuery()
      try Iterator.continually(rows.next()).takeWhile(identity).map(_ => read(rows)).toList
      finally rows.close()
    finally statement.close()
  }

  private val interruptedSql = "UPDATE research_mention_drafts SET status = 'failed', failure_reason = '发送中断；先去目标平台核对，避免重复评论', updated_at = CURRENT_TIMESTAMP WHERE status = 'sending' AND updated_at < CURRENT_TIMESTAMP - INTERVAL '5 minutes'"
  def markInterrupted(connection: Connection): IO[Int] = IO.blocking {
    val statement = connection.prepareStatement(interruptedSql)
    try statement.executeUpdate()
    finally statement.close()
  }

  private val publishedSql = "UPDATE research_mention_drafts SET status = 'published', remote_comment_id = ?, failure_reason = NULL, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND status = 'sending'"
  def markPublished(connection: Connection, id: ResearchMentionDraftId, remoteId: ResearchRemoteCommentId): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(publishedSql)
    try
      statement.setString(1, remoteId.value)
      statement.setLong(2, id.value)
      statement.executeUpdate() == 1
    finally statement.close()
  }

  private val failedSql = "UPDATE research_mention_drafts SET status = 'failed', failure_reason = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND status = 'sending'"
  def markFailed(connection: Connection, id: ResearchMentionDraftId, reason: String): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(failedSql)
    try
      statement.setString(1, reason.take(200))
      statement.setLong(2, id.value)
      statement.executeUpdate() == 1
    finally statement.close()
  }

  private def read(rows: ResultSet): ResearchMentionDraft =
    val source = ResearchSourceUrl.fromString(rows.getString("source_url"))
      .fold(error => throw new IllegalStateException(error), identity)
    val platform = ResearchPlatform.fromString(rows.getString("platform"))
      .fold(error => throw new IllegalStateException(error), identity)
    if source.platform != platform then throw new IllegalStateException("Mention source platform mismatch")
    ResearchMentionDraft(
      id = ResearchMentionDraftId.fromLong(rows.getLong("id")).fold(error => throw new IllegalStateException(error), identity),
      ownerId = UserId.fromLong(rows.getLong("owner_id")).fold(error => throw new IllegalStateException(error), identity),
      platform = platform, sourceUrl = source,
      title = ResearchTitle.fromString(rows.getString("title")).fold(error => throw new IllegalStateException(error), identity),
      accountId = ResearchMentionAccountId.fromString(rows.getString("account_id")).fold(error => throw new IllegalStateException(error), identity),
      displayName = ResearchMentionName.fromString(rows.getString("display_name")).fold(error => throw new IllegalStateException(error), identity),
      text = ResearchMentionText.fromString(rows.getString("text")).fold(error => throw new IllegalStateException(error), identity),
      status = ResearchMentionStatus.fromString(rows.getString("status")).fold(error => throw new IllegalStateException(error), identity),
      remoteCommentId = Option(rows.getString("remote_comment_id")).map(raw => ResearchRemoteCommentId.fromString(raw).fold(error => throw new IllegalStateException(error), identity)),
      failureReason = Option(rows.getString("failure_reason")),
      createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant)
    )
