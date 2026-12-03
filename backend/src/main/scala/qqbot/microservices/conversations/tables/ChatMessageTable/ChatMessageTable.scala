package qqbot.microservices.conversations.tables.ChatMessageTable

import cats.effect.IO
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.conversations.objects.{
  ChatMessage,
  ConversationId,
  MessageContent,
  MessageId,
  MessageRole
}
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet}

object ChatMessageTable:
  private val insertSql =
    """
      |INSERT INTO chat_messages (conversation_id, role, content)
      |VALUES (?, ?, ?)
      |RETURNING id, conversation_id, role, content, created_at
      |""".stripMargin

  def insert(
    connection: Connection,
    conversationId: ConversationId,
    role: MessageRole,
    content: MessageContent
  ): IO[ChatMessage] =
    IO.blocking {
      val statement = connection.prepareStatement(insertSql)
      try
        statement.setLong(1, conversationId.value)
        statement.setString(2, MessageRole.toString(role))
        statement.setString(3, content.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then readMessage(rows)
          else throw new IllegalStateException("Message insert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val findByIdSql =
    """
      |SELECT id, conversation_id, role, content, created_at
      |FROM chat_messages
      |WHERE id = ?
      |""".stripMargin

  def findById(
    connection: Connection,
    id: MessageId
  ): IO[Option[ChatMessage]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByIdSql)
      try
        statement.setLong(1, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readMessage(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val listByConversationIdSql =
    """
      |SELECT id, conversation_id, role, content, created_at
      |FROM chat_messages
      |WHERE conversation_id = ?
      |ORDER BY created_at ASC, id ASC
      |""".stripMargin

  def listByConversationId(
    connection: Connection,
    conversationId: ConversationId
  ): IO[List[ChatMessage]] =
    IO.blocking {
      val statement = connection.prepareStatement(listByConversationIdSql)
      try
        statement.setLong(1, conversationId.value)
        val rows = statement.executeQuery()
        try
          Iterator
            .continually(rows.next())
            .takeWhile(identity)
            .map(_ => readMessage(rows))
            .toList
        finally rows.close()
      finally statement.close()
    }

  private val listRecentByConversationIdSql =
    """
      |SELECT id, conversation_id, role, content, created_at
      |FROM (
      |  SELECT id, conversation_id, role, content, created_at
      |  FROM chat_messages
      |  WHERE conversation_id = ?
      |  ORDER BY created_at DESC, id DESC
      |  LIMIT ?
      |) recent_messages
      |ORDER BY created_at ASC, id ASC
      |""".stripMargin

  def listRecentByConversationId(
    connection: Connection,
    conversationId: ConversationId,
    limit: Int
  ): IO[List[ChatMessage]] =
    IO.blocking {
      val statement = connection.prepareStatement(listRecentByConversationIdSql)
      try
        statement.setLong(1, conversationId.value)
        statement.setInt(2, limit)
        val rows = statement.executeQuery()
        try
          Iterator
            .continually(rows.next())
            .takeWhile(identity)
            .map(_ => readMessage(rows))
            .toList
        finally rows.close()
      finally statement.close()
    }

  private val listAfterIdByConversationIdSql =
    """
      |SELECT id, conversation_id, role, content, created_at
      |FROM chat_messages
      |WHERE conversation_id = ? AND id > ?
      |ORDER BY id ASC
      |""".stripMargin

  def listAfterIdByConversationId(
    connection: Connection,
    conversationId: ConversationId,
    afterMessageId: Option[MessageId]
  ): IO[List[ChatMessage]] =
    IO.blocking {
      val statement = connection.prepareStatement(listAfterIdByConversationIdSql)
      try
        statement.setLong(1, conversationId.value)
        statement.setLong(2, afterMessageId.map(_.value).getOrElse(0L))
        val rows = statement.executeQuery()
        try
          Iterator.continually(rows.next()).takeWhile(identity)
            .map(_ => readMessage(rows)).toList
        finally rows.close()
      finally statement.close()
    }

  private val countByBotIdSql =
    """
      |SELECT COUNT(*) AS message_count
      |FROM chat_messages messages
      |JOIN conversations conversations
      |  ON conversations.id = messages.conversation_id
      |WHERE conversations.bot_id = ?
      |""".stripMargin

  def countByBotId(connection: Connection, botId: BotId): IO[Long] =
    IO.blocking {
      val statement = connection.prepareStatement(countByBotIdSql)
      try
        statement.setLong(1, botId.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then rows.getLong("message_count")
          else throw new IllegalStateException("Message count returned no row")
        finally rows.close()
      finally statement.close()
    }

  private def readMessage(rows: ResultSet): ChatMessage =
    ChatMessage(
      id = readStored("id", rows.getLong("id"))(MessageId.fromLong),
      conversationId = readStored("conversation_id", rows.getLong("conversation_id"))(
        ConversationId.fromLong
      ),
      role = MessageRole
        .fromString(rows.getString("role"))
        .fold(error => throw new IllegalStateException(error), identity),
      content = readStored("content", rows.getString("content"))(
        MessageContent.fromString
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
