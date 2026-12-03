package qqbot.microservices.research.tables.ResearchMentionProfileTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.*
import java.sql.{Connection, ResultSet}

object ResearchMentionProfileTable:
  private val upsertSql = """
    |INSERT INTO research_mention_profiles(owner_id, platform, account_id, display_name)
    |VALUES (?, ?, ?, ?)
    |ON CONFLICT(owner_id, platform) DO UPDATE SET
    |  account_id = EXCLUDED.account_id, display_name = EXCLUDED.display_name
    |RETURNING id, owner_id, platform, account_id, display_name
    |""".stripMargin
  def upsert(connection: Connection, ownerId: UserId, platform: ResearchPlatform,
    accountId: ResearchMentionAccountId, name: ResearchMentionName): IO[ResearchMentionProfile] = IO.blocking {
    val statement = connection.prepareStatement(upsertSql)
    try
      statement.setLong(1, ownerId.value)
      statement.setString(2, ResearchPlatform.toString(platform))
      statement.setString(3, accountId.value)
      statement.setString(4, name.value)
      val rows = statement.executeQuery()
      try if rows.next() then read(rows) else throw new IllegalStateException("Mention profile upsert returned no row")
      finally rows.close()
    finally statement.close()
  }

  private val listSql =
    "SELECT id, owner_id, platform, account_id, display_name FROM research_mention_profiles WHERE owner_id = ? ORDER BY platform"
  def list(connection: Connection, ownerId: UserId): IO[List[ResearchMentionProfile]] = IO.blocking {
    val statement = connection.prepareStatement(listSql)
    try
      statement.setLong(1, ownerId.value)
      val rows = statement.executeQuery()
      try Iterator.continually(rows.next()).takeWhile(identity).map(_ => read(rows)).toList
      finally rows.close()
    finally statement.close()
  }

  private val findSql =
    "SELECT id, owner_id, platform, account_id, display_name FROM research_mention_profiles WHERE owner_id = ? AND platform = ?"
  def find(connection: Connection, ownerId: UserId, platform: ResearchPlatform): IO[Option[ResearchMentionProfile]] = IO.blocking {
    val statement = connection.prepareStatement(findSql)
    try
      statement.setLong(1, ownerId.value)
      statement.setString(2, ResearchPlatform.toString(platform))
      val rows = statement.executeQuery()
      try if rows.next() then Some(read(rows)) else None
      finally rows.close()
    finally statement.close()
  }

  private val deleteSql = "DELETE FROM research_mention_profiles WHERE owner_id = ? AND platform = ?"
  def delete(connection: Connection, ownerId: UserId, platform: ResearchPlatform): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(deleteSql)
    try
      statement.setLong(1, ownerId.value)
      statement.setString(2, ResearchPlatform.toString(platform))
      statement.executeUpdate() == 1
    finally statement.close()
  }

  private def read(rows: ResultSet): ResearchMentionProfile = ResearchMentionProfile(
    id = ResearchMentionProfileId.fromLong(rows.getLong("id")).fold(error => throw new IllegalStateException(error), identity),
    ownerId = UserId.fromLong(rows.getLong("owner_id")).fold(error => throw new IllegalStateException(error), identity),
    platform = ResearchPlatform.fromString(rows.getString("platform")).fold(error => throw new IllegalStateException(error), identity),
    accountId = ResearchMentionAccountId.fromString(rows.getString("account_id")).fold(error => throw new IllegalStateException(error), identity),
    displayName = ResearchMentionName.fromString(rows.getString("display_name")).fold(error => throw new IllegalStateException(error), identity)
  )
