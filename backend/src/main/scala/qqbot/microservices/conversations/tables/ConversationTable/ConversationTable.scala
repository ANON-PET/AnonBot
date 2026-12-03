package qqbot.microservices.conversations.tables.ConversationTable

import cats.effect.IO
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.conversations.objects.{
  Conversation,
  ConversationChannel,
  ConversationId,
  ConversationTitle,
  ExternalChatId
}
import qqbot.microservices.deployments.objects.DeploymentId
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet}

object ConversationTable:
  private val getOrCreateWebSandboxSql =
    """
      |INSERT INTO conversations (bot_id, channel, title)
      |VALUES (?, 'web_sandbox', ?)
      |ON CONFLICT (bot_id) WHERE channel = 'web_sandbox'
      |DO UPDATE SET title = conversations.title
      |RETURNING id, bot_id, deployment_id, external_chat_id, channel, title,
      |          created_at, last_message_at
      |""".stripMargin

  def getOrCreateWebSandbox(
    connection: Connection,
    botId: BotId,
    title: ConversationTitle
  ): IO[Conversation] =
    IO.blocking {
      val statement = connection.prepareStatement(getOrCreateWebSandboxSql)
      try
        statement.setLong(1, botId.value)
        statement.setString(2, title.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then readConversation(rows)
          else throw new IllegalStateException("Web sandbox upsert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val getOrCreateQQPrivateSql =
    """
      |INSERT INTO conversations (
      |  bot_id, deployment_id, external_chat_id, channel, title
      |)
      |VALUES (?, ?, ?, 'qq_private', ?)
      |ON CONFLICT (deployment_id, external_chat_id)
      |  WHERE channel = 'qq_private'
      |DO UPDATE SET title = EXCLUDED.title
      |RETURNING id, bot_id, deployment_id, external_chat_id, channel, title,
      |          created_at, last_message_at
      |""".stripMargin

  def getOrCreateQQPrivate(
    connection: Connection,
    botId: BotId,
    deploymentId: DeploymentId,
    externalChatId: ExternalChatId,
    title: ConversationTitle
  ): IO[Conversation] =
    IO.blocking {
      val statement = connection.prepareStatement(getOrCreateQQPrivateSql)
      try
        statement.setLong(1, botId.value)
        statement.setLong(2, deploymentId.value)
        statement.setString(3, externalChatId.value)
        statement.setString(4, title.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then readConversation(rows)
          else throw new IllegalStateException("QQ private upsert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val findByIdSql =
    """
      |SELECT id, bot_id, deployment_id, external_chat_id, channel, title,
      |       created_at, last_message_at
      |FROM conversations
      |WHERE id = ?
      |""".stripMargin

  def findById(
    connection: Connection,
    id: ConversationId
  ): IO[Option[Conversation]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByIdSql)
      try
        statement.setLong(1, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readConversation(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val findWebSandboxByBotIdSql =
    """
      |SELECT id, bot_id, deployment_id, external_chat_id, channel, title,
      |       created_at, last_message_at
      |FROM conversations
      |WHERE bot_id = ? AND channel = 'web_sandbox'
      |""".stripMargin

  def findWebSandboxByBotId(
    connection: Connection,
    botId: BotId
  ): IO[Option[Conversation]] =
    IO.blocking {
      val statement = connection.prepareStatement(findWebSandboxByBotIdSql)
      try
        statement.setLong(1, botId.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readConversation(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val listByBotIdSql =
    """
      |SELECT id, bot_id, deployment_id, external_chat_id, channel, title,
      |       created_at, last_message_at
      |FROM conversations
      |WHERE bot_id = ?
      |ORDER BY last_message_at DESC, id DESC
      |LIMIT 100
      |""".stripMargin

  def listByBotId(connection: Connection, botId: BotId): IO[List[Conversation]] =
    IO.blocking {
      val statement = connection.prepareStatement(listByBotIdSql)
      try
        statement.setLong(1, botId.value)
        val rows = statement.executeQuery()
        try
          val builder = List.newBuilder[Conversation]
          while rows.next() do builder += readConversation(rows)
          builder.result()
        finally rows.close()
      finally statement.close()
    }

  private val touchSql =
    """
      |UPDATE conversations
      |SET last_message_at = CURRENT_TIMESTAMP
      |WHERE id = ?
      |RETURNING id, bot_id, deployment_id, external_chat_id, channel, title,
      |          created_at, last_message_at
      |""".stripMargin

  def touch(
    connection: Connection,
    id: ConversationId
  ): IO[Option[Conversation]] =
    IO.blocking {
      val statement = connection.prepareStatement(touchSql)
      try
        statement.setLong(1, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readConversation(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val countByBotIdSql =
    """
      |SELECT COUNT(*) AS conversation_count
      |FROM conversations
      |WHERE bot_id = ?
      |""".stripMargin

  def countByBotId(connection: Connection, botId: BotId): IO[Long] =
    IO.blocking {
      val statement = connection.prepareStatement(countByBotIdSql)
      try
        statement.setLong(1, botId.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then rows.getLong("conversation_count")
          else throw new IllegalStateException("Conversation count returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val findLastActiveAtByBotIdSql =
    """
      |SELECT MAX(last_message_at) AS last_active_at
      |FROM conversations
      |WHERE bot_id = ?
      |""".stripMargin

  def findLastActiveAtByBotId(
    connection: Connection,
    botId: BotId
  ): IO[Option[Timestamp]] =
    IO.blocking {
      val statement = connection.prepareStatement(findLastActiveAtByBotIdSql)
      try
        statement.setLong(1, botId.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then
            Option(rows.getTimestamp("last_active_at"))
              .map(value => Timestamp.fromInstant(value.toInstant))
          else throw new IllegalStateException("Last activity query returned no row")
        finally rows.close()
      finally statement.close()
    }

  private def readConversation(rows: ResultSet): Conversation =
    val rawDeploymentId = rows.getLong("deployment_id")
    val deploymentId =
      if rows.wasNull() then None
      else Some(readStored("deployment_id", rawDeploymentId)(DeploymentId.fromLong))

    Conversation(
      id = readStored("id", rows.getLong("id"))(ConversationId.fromLong),
      botId = readStored("bot_id", rows.getLong("bot_id"))(BotId.fromLong),
      deploymentId = deploymentId,
      externalChatId = Option(rows.getString("external_chat_id"))
        .map(raw => readStored("external_chat_id", raw)(ExternalChatId.fromString)),
      channel = ConversationChannel
        .fromString(rows.getString("channel"))
        .fold(error => throw new IllegalStateException(error), identity),
      title = readStored("title", rows.getString("title"))(
        ConversationTitle.fromString
      ),
      createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant),
      lastMessageAt = Timestamp.fromInstant(
        rows.getTimestamp("last_message_at").toInstant
      )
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
