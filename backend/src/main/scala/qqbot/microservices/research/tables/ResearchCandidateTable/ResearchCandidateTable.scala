package qqbot.microservices.research.tables.ResearchCandidateTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.*
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet}

object ResearchCandidateTable:
  private val findByIdAndOwnerSql =
    """SELECT c.id, c.watch_id, c.source_url, c.title, c.description,
      |       c.author, c.match_count, c.created_at
      |FROM research_candidates c JOIN research_watches w ON w.id = c.watch_id
      |WHERE c.id = ? AND w.owner_id = ?""".stripMargin

  def findByIdAndOwner(connection: Connection, id: ResearchCandidateId, ownerId: UserId): IO[Option[ResearchCandidate]] = IO.blocking {
    val statement = connection.prepareStatement(findByIdAndOwnerSql)
    try
      statement.setLong(1, id.value)
      statement.setLong(2, ownerId.value)
      val rows = statement.executeQuery()
      try if rows.next() then Some(readCandidate(rows)) else None
      finally rows.close()
    finally statement.close()
  }

  private val insertIfAbsentSql =
    """
      |INSERT INTO research_candidates (
      |  watch_id, source_url, title, description, author, match_count
      |) VALUES (?, ?, ?, ?, ?, ?)
      |ON CONFLICT (watch_id, source_url) DO NOTHING
      |""".stripMargin

  def insertIfAbsent(
    connection: Connection,
    watchId: ResearchWatchId,
    discovered: DiscoveredResearchSource,
    matchCount: ResearchMatchCount
  ): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(insertIfAbsentSql)
    try
      statement.setLong(1, watchId.value)
      statement.setString(2, discovered.source.sourceUrl.value)
      statement.setString(3, discovered.source.title.value)
      statement.setString(4, discovered.source.description.map(_.value).orNull)
      statement.setString(5, discovered.source.author.map(_.value).orNull)
      statement.setInt(6, matchCount.value)
      statement.executeUpdate() == 1
    finally statement.close()
  }

  private val listByOwnerSql =
    """
      |SELECT c.id, c.watch_id, c.source_url, c.title, c.description,
      |       c.author, c.match_count, c.created_at
      |FROM research_candidates c
      |JOIN research_watches w ON w.id = c.watch_id
      |WHERE w.owner_id = ?
      |ORDER BY c.match_count DESC, c.created_at DESC, c.id DESC
      |LIMIT 200
      |""".stripMargin

  def listByOwner(connection: Connection, ownerId: UserId): IO[List[ResearchCandidate]] =
    IO.blocking {
      val statement = connection.prepareStatement(listByOwnerSql)
      try
        statement.setLong(1, ownerId.value)
        val rows = statement.executeQuery()
        try Iterator.continually(rows.next()).takeWhile(identity).map(_ => readCandidate(rows)).toList
        finally rows.close()
      finally statement.close()
    }

  private def readCandidate(rows: ResultSet): ResearchCandidate =
    val sourceUrl = ResearchSourceUrl.fromString(rows.getString("source_url"))
      .fold(error => throw new IllegalStateException(error), identity)
    val title = ResearchTitle.fromString(rows.getString("title"))
      .fold(error => throw new IllegalStateException(error), identity)
    val description = Option(rows.getString("description")).map(value =>
      ResearchDescription.fromString(value).fold(error => throw new IllegalStateException(error), identity)
    )
    val author = Option(rows.getString("author")).map(value =>
      ResearchAuthorName.fromString(value).fold(error => throw new IllegalStateException(error), identity)
    )
    ResearchCandidate(
      id = ResearchCandidateId.fromLong(rows.getLong("id")).fold(error => throw new IllegalStateException(error), identity),
      watchId = ResearchWatchId.fromLong(rows.getLong("watch_id")).fold(error => throw new IllegalStateException(error), identity),
      source = InspectedResearchSource(sourceUrl, sourceUrl.platform, title, description, author),
      matchCount = ResearchMatchCount.fromInt(rows.getInt("match_count")).fold(error => throw new IllegalStateException(error), identity),
      createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant)
    )
