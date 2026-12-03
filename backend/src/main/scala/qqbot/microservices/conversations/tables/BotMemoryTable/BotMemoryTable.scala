package qqbot.microservices.conversations.tables.BotMemoryTable

import cats.effect.IO
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.conversations.objects.*
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet}

object BotMemoryTable:
  private val insertSummarySql =
    """
      |INSERT INTO bot_memories (
      |  bot_id, source_conversation_id, source, scope, visibility,
      |  content, covered_through_message_id
      |)
      |VALUES (?, ?, ?, ?, ?, ?, ?)
      |ON CONFLICT (source_conversation_id, covered_through_message_id) DO NOTHING
      |RETURNING id, bot_id, source_conversation_id, source, scope, visibility,
      |          content, covered_through_message_id, created_at
      |""".stripMargin

  def insertConversationSummary(
    connection: Connection,
    botId: BotId,
    conversationId: ConversationId,
    content: MemoryContent,
    coveredThroughMessageId: MessageId
  ): IO[Option[BotMemory]] =
    IO.blocking {
      val statement = connection.prepareStatement(insertSummarySql)
      try
        statement.setLong(1, botId.value)
        statement.setLong(2, conversationId.value)
        statement.setString(3, MemorySource.toString(MemorySource.ConversationSummary))
        statement.setString(4, MemoryScope.toString(MemoryScope.Bot))
        statement.setString(5, MemoryVisibility.toString(MemoryVisibility.OwnerAndModel))
        statement.setString(6, content.value)
        statement.setLong(7, coveredThroughMessageId.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readMemory(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val listByBotIdSql =
    """
      |SELECT id, bot_id, source_conversation_id, source, scope, visibility,
      |       content, covered_through_message_id, created_at
      |FROM bot_memories
      |WHERE bot_id = ?
      |ORDER BY created_at DESC, id DESC
      |""".stripMargin

  def listByBotId(connection: Connection, botId: BotId): IO[List[BotMemory]] =
    IO.blocking {
      val statement = connection.prepareStatement(listByBotIdSql)
      try
        statement.setLong(1, botId.value)
        val rows = statement.executeQuery()
        try
          Iterator.continually(rows.next()).takeWhile(identity)
            .map(_ => readMemory(rows)).toList
        finally rows.close()
      finally statement.close()
    }

  private val latestCoveredMessageIdSql =
    """
      |SELECT covered_through_message_id
      |FROM bot_memories
      |WHERE source_conversation_id = ?
      |  AND covered_through_message_id IS NOT NULL
      |ORDER BY covered_through_message_id DESC
      |LIMIT 1
      |""".stripMargin

  def findLatestCoveredMessageId(
    connection: Connection,
    conversationId: ConversationId
  ): IO[Option[MessageId]] =
    IO.blocking {
      val statement = connection.prepareStatement(latestCoveredMessageIdSql)
      try
        statement.setLong(1, conversationId.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then
            Some(readStored("covered_through_message_id", rows.getLong(1))(MessageId.fromLong))
          else None
        finally rows.close()
      finally statement.close()
    }

  private val deleteByIdAndBotIdSql =
    "DELETE FROM bot_memories WHERE id = ? AND bot_id = ?"

  def deleteByIdAndBotId(
    connection: Connection,
    id: BotMemoryId,
    botId: BotId
  ): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(deleteByIdAndBotIdSql)
      try
        statement.setLong(1, id.value)
        statement.setLong(2, botId.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private def readMemory(rows: ResultSet): BotMemory =
    BotMemory(
      id = readStored("id", rows.getLong("id"))(BotMemoryId.fromLong),
      botId = readStored("bot_id", rows.getLong("bot_id"))(BotId.fromLong),
      sourceConversationId = optionalId(rows, "source_conversation_id")(ConversationId.fromLong),
      source = readStored("source", rows.getString("source"))(MemorySource.fromString),
      scope = readStored("scope", rows.getString("scope"))(MemoryScope.fromString),
      visibility = readStored("visibility", rows.getString("visibility"))(MemoryVisibility.fromString),
      content = readStored("content", rows.getString("content"))(MemoryContent.fromString),
      coveredThroughMessageId = optionalId(rows, "covered_through_message_id")(MessageId.fromLong),
      createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant)
    )

  private def optionalId[Value](
    rows: ResultSet,
    columnName: String
  )(parse: Long => Either[String, Value]): Option[Value] =
    val value = rows.getLong(columnName)
    if rows.wasNull() then None else Some(readStored(columnName, value)(parse))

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
