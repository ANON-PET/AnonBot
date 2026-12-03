package qqbot.microservices.research.tables.ResearchItemTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.*
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet}

object ResearchItemTable:
  private val insertOrUpdateSql =
    """
      |INSERT INTO research_items (
      |  owner_id, platform, source_url, title, summary
      |)
      |VALUES (?, ?, ?, ?, ?)
      |ON CONFLICT (owner_id, source_url) DO UPDATE SET
      |  platform = EXCLUDED.platform,
      |  title = EXCLUDED.title,
      |  summary = EXCLUDED.summary,
      |  created_at = CURRENT_TIMESTAMP
      |RETURNING id, owner_id, platform, source_url, title, summary, created_at
      |""".stripMargin

  def insertOrUpdate(
    connection: Connection,
    ownerId: UserId,
    platform: ResearchPlatform,
    sourceUrl: ResearchSourceUrl,
    title: ResearchTitle,
    summary: ResearchSummary
  ): IO[ResearchItem] =
    IO.blocking {
      val statement = connection.prepareStatement(insertOrUpdateSql)
      try
        statement.setLong(1, ownerId.value)
        statement.setString(2, ResearchPlatform.toString(platform))
        statement.setString(3, sourceUrl.value)
        statement.setString(4, title.value)
        statement.setString(5, summary.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then readItem(rows)
          else throw new IllegalStateException("Research item upsert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val listByOwnerIdSql =
    """
      |SELECT id, owner_id, platform, source_url, title, summary, created_at
      |FROM research_items
      |WHERE owner_id = ?
      |ORDER BY created_at DESC, id DESC
      |""".stripMargin

  def listByOwnerId(
    connection: Connection,
    ownerId: UserId
  ): IO[List[ResearchItem]] =
    IO.blocking {
      val statement = connection.prepareStatement(listByOwnerIdSql)
      try
        statement.setLong(1, ownerId.value)
        val rows = statement.executeQuery()
        try
          Iterator.continually(rows.next()).takeWhile(identity)
            .map(_ => readItem(rows)).toList
        finally rows.close()
      finally statement.close()
    }

  private val deleteByIdAndOwnerIdSql =
    "DELETE FROM research_items WHERE id = ? AND owner_id = ?"

  def deleteByIdAndOwnerId(
    connection: Connection,
    id: ResearchItemId,
    ownerId: UserId
  ): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(deleteByIdAndOwnerIdSql)
      try
        statement.setLong(1, id.value)
        statement.setLong(2, ownerId.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private def readItem(rows: ResultSet): ResearchItem =
    ResearchItem(
      id = readStored("id", rows.getLong("id"))(ResearchItemId.fromLong),
      ownerId = readStored("owner_id", rows.getLong("owner_id"))(UserId.fromLong),
      platform = readStored("platform", rows.getString("platform"))(
        ResearchPlatform.fromString
      ),
      sourceUrl = readStored("source_url", rows.getString("source_url"))(
        ResearchSourceUrl.fromString
      ),
      title = readStored("title", rows.getString("title"))(ResearchTitle.fromString),
      summary = readStored("summary", rows.getString("summary"))(
        ResearchSummary.fromString
      ),
      createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant)
    )

  private def readStored[Value](
    columnName: String,
    rawValue: String
  )(parse: String => Either[String, Value]): Value =
    parse(rawValue).fold(
      error => throw new IllegalStateException(s"Invalid $columnName: $error"),
      identity
    )

  private def readStored[Value](
    columnName: String,
    rawValue: Long
  )(parse: Long => Either[String, Value]): Value =
    parse(rawValue).fold(
      error => throw new IllegalStateException(s"Invalid $columnName: $error"),
      identity
    )
