package qqbot.microservices.research.tables.ResearchWatchTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.*
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet}

object ResearchWatchTable:
  private val insertSql =
    """
      |INSERT INTO research_watches (owner_id, platform, query, preference)
      |VALUES (?, ?, ?, ?)
      |ON CONFLICT (owner_id, platform, query, preference)
      |DO UPDATE SET query = EXCLUDED.query
      |RETURNING id, owner_id, platform, query, preference, last_attempt_at, last_checked_at, last_error, created_at
      |""".stripMargin

  def insert(
    connection: Connection,
    ownerId: UserId,
    platform: ResearchPlatform,
    query: ResearchSearchQuery,
    preference: ResearchPreference
  ): IO[ResearchWatch] = IO.blocking {
    val statement = connection.prepareStatement(insertSql)
    try
      statement.setLong(1, ownerId.value)
      statement.setString(2, ResearchPlatform.toString(platform))
      statement.setString(3, query.value)
      statement.setString(4, preference.value)
      val rows = statement.executeQuery()
      try
        if rows.next() then readWatch(rows)
        else throw new IllegalStateException("Watch insert returned no row")
      finally rows.close()
    finally statement.close()
  }

  private val listByOwnerSql =
    """
      |SELECT id, owner_id, platform, query, preference, last_attempt_at, last_checked_at, last_error, created_at
      |FROM research_watches WHERE owner_id = ? ORDER BY created_at DESC, id DESC
      |""".stripMargin

  def listByOwner(connection: Connection, ownerId: UserId): IO[List[ResearchWatch]] =
    IO.blocking {
      val statement = connection.prepareStatement(listByOwnerSql)
      try
        statement.setLong(1, ownerId.value)
        val rows = statement.executeQuery()
        try Iterator.continually(rows.next()).takeWhile(identity).map(_ => readWatch(rows)).toList
        finally rows.close()
      finally statement.close()
    }

  private val findByIdAndOwnerSql =
    """
      |SELECT id, owner_id, platform, query, preference, last_attempt_at, last_checked_at, last_error, created_at
      |FROM research_watches WHERE id = ? AND owner_id = ?
      |""".stripMargin

  def findByIdAndOwner(connection: Connection, id: ResearchWatchId, ownerId: UserId): IO[Option[ResearchWatch]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByIdAndOwnerSql)
      try
        statement.setLong(1, id.value)
        statement.setLong(2, ownerId.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readWatch(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val listDueSql =
    """
      |SELECT id, owner_id, platform, query, preference, last_attempt_at, last_checked_at, last_error, created_at
      |FROM research_watches
      |WHERE (last_checked_at IS NULL OR last_checked_at <= CURRENT_TIMESTAMP - INTERVAL '1 day')
      |  AND (last_attempt_at IS NULL OR last_attempt_at <= CURRENT_TIMESTAMP - INTERVAL '1 hour')
      |ORDER BY last_checked_at NULLS FIRST, id
      |LIMIT 20
      |""".stripMargin

  def listDue(connection: Connection): IO[List[ResearchWatch]] = IO.blocking {
    val statement = connection.prepareStatement(listDueSql)
    try
      val rows = statement.executeQuery()
      try Iterator.continually(rows.next()).takeWhile(identity).map(_ => readWatch(rows)).toList
      finally rows.close()
    finally statement.close()
  }

  private val markAttemptSql =
    "UPDATE research_watches SET last_attempt_at = CURRENT_TIMESTAMP WHERE id = ?"

  def markAttempt(connection: Connection, id: ResearchWatchId): IO[Unit] = IO.blocking {
    val statement = connection.prepareStatement(markAttemptSql)
    try
      statement.setLong(1, id.value)
      statement.executeUpdate()
    finally statement.close()
  }.void

  private val markCheckedSql =
    "UPDATE research_watches SET last_checked_at = CURRENT_TIMESTAMP, last_error = NULL WHERE id = ?"

  def markChecked(connection: Connection, id: ResearchWatchId): IO[Unit] = IO.blocking {
    val statement = connection.prepareStatement(markCheckedSql)
    try
      statement.setLong(1, id.value)
      statement.executeUpdate()
    finally statement.close()
  }.void

  private val markFailedSql =
    "UPDATE research_watches SET last_error = ? WHERE id = ?"

  def markFailed(connection: Connection, id: ResearchWatchId, message: String): IO[Unit] = IO.blocking {
    val statement = connection.prepareStatement(markFailedSql)
    try
      statement.setString(1, message.take(500))
      statement.setLong(2, id.value)
      statement.executeUpdate()
    finally statement.close()
  }.void

  private val deleteByIdAndOwnerSql =
    "DELETE FROM research_watches WHERE id = ? AND owner_id = ?"

  def deleteByIdAndOwner(connection: Connection, id: ResearchWatchId, ownerId: UserId): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(deleteByIdAndOwnerSql)
      try
        statement.setLong(1, id.value)
        statement.setLong(2, ownerId.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private def readWatch(rows: ResultSet): ResearchWatch = ResearchWatch(
    id = ResearchWatchId.fromLong(rows.getLong("id")).fold(error => throw new IllegalStateException(error), identity),
    ownerId = UserId.fromLong(rows.getLong("owner_id")).fold(error => throw new IllegalStateException(error), identity),
    platform = ResearchPlatform.fromString(rows.getString("platform")).fold(error => throw new IllegalStateException(error), identity),
    query = ResearchSearchQuery.fromString(rows.getString("query")).fold(error => throw new IllegalStateException(error), identity),
    preference = ResearchPreference.fromString(rows.getString("preference")).fold(error => throw new IllegalStateException(error), identity),
    lastAttemptAt = Option(rows.getTimestamp("last_attempt_at")).map(value => Timestamp.fromInstant(value.toInstant)),
    lastCheckedAt = Option(rows.getTimestamp("last_checked_at")).map(value => Timestamp.fromInstant(value.toInstant)),
    lastError = Option(rows.getString("last_error")),
    createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant)
  )
