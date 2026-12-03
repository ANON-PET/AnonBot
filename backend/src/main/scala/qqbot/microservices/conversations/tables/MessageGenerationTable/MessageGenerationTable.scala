package qqbot.microservices.conversations.tables.MessageGenerationTable

import cats.effect.IO
import qqbot.microservices.conversations.objects.*
import qqbot.microservices.conversations.objects.model.ModelProviderFailure
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet}

object MessageGenerationTable:
  private val acquireRequestLockSql = "SELECT pg_advisory_xact_lock(?)"

  def acquireRequestLock(
    connection: Connection,
    clientRequestId: ClientRequestId
  ): IO[Unit] =
    IO.blocking {
      val lockKey =
        clientRequestId.value.getMostSignificantBits ^
          clientRequestId.value.getLeastSignificantBits
      val statement = connection.prepareStatement(acquireRequestLockSql)
      try
        statement.setLong(1, lockKey)
        val rows = statement.executeQuery()
        try rows.next()
        finally rows.close()
      finally statement.close()
    }.void

  private val insertPendingSql =
    """
      |INSERT INTO message_generations (
      |  conversation_id, user_message_id, client_request_id, status
      |)
      |VALUES (?, ?, ?, 'pending')
      |RETURNING id, conversation_id, user_message_id, assistant_message_id,
      |          client_request_id, status, provider, model_name,
      |          failure_code, failure_message, failure_retryable, attempts,
      |          created_at, updated_at
      |""".stripMargin

  def insertPending(
    connection: Connection,
    conversationId: ConversationId,
    userMessageId: MessageId,
    clientRequestId: ClientRequestId
  ): IO[MessageGeneration] =
    IO.blocking {
      val statement = connection.prepareStatement(insertPendingSql)
      try
        statement.setLong(1, conversationId.value)
        statement.setLong(2, userMessageId.value)
        statement.setObject(3, clientRequestId.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then readGeneration(rows)
          else throw new IllegalStateException("Generation insert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val findByClientRequestIdForUpdateSql =
    """
      |SELECT id, conversation_id, user_message_id, assistant_message_id,
      |       client_request_id, status, provider, model_name,
      |       failure_code, failure_message, failure_retryable, attempts,
      |       created_at, updated_at
      |FROM message_generations
      |WHERE client_request_id = ?
      |FOR UPDATE
      |""".stripMargin

  def findByClientRequestIdForUpdate(
    connection: Connection,
    clientRequestId: ClientRequestId
  ): IO[Option[MessageGeneration]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByClientRequestIdForUpdateSql)
      try
        statement.setObject(1, clientRequestId.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readGeneration(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val markGeneratingSql =
    """
      |UPDATE message_generations
      |SET status = 'generating',
      |    provider = ?,
      |    model_name = ?,
      |    failure_code = NULL,
      |    failure_message = NULL,
      |    failure_retryable = FALSE,
      |    attempts = attempts + 1,
      |    updated_at = CURRENT_TIMESTAMP
      |WHERE id = ? AND attempts < 3
      |RETURNING id, conversation_id, user_message_id, assistant_message_id,
      |          client_request_id, status, provider, model_name,
      |          failure_code, failure_message, failure_retryable, attempts,
      |          created_at, updated_at
      |""".stripMargin

  def markGenerating(
    connection: Connection,
    id: MessageGenerationId,
    provider: ModelProviderName,
    model: ModelName
  ): IO[Option[MessageGeneration]] =
    IO.blocking {
      val statement = connection.prepareStatement(markGeneratingSql)
      try
        statement.setString(1, ModelProviderName.toString(provider))
        statement.setString(2, model.value)
        statement.setLong(3, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readGeneration(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val markCompletedSql =
    """
      |UPDATE message_generations
      |SET status = 'completed',
      |    assistant_message_id = ?,
      |    provider = ?,
      |    model_name = ?,
      |    failure_code = NULL,
      |    failure_message = NULL,
      |    failure_retryable = FALSE,
      |    updated_at = CURRENT_TIMESTAMP
      |WHERE id = ?
      |RETURNING id, conversation_id, user_message_id, assistant_message_id,
      |          client_request_id, status, provider, model_name,
      |          failure_code, failure_message, failure_retryable, attempts,
      |          created_at, updated_at
      |""".stripMargin

  def markCompleted(
    connection: Connection,
    id: MessageGenerationId,
    assistantMessageId: MessageId,
    provider: ModelProviderName,
    model: ModelName
  ): IO[MessageGeneration] =
    IO.blocking {
      val statement = connection.prepareStatement(markCompletedSql)
      try
        statement.setLong(1, assistantMessageId.value)
        statement.setString(2, ModelProviderName.toString(provider))
        statement.setString(3, model.value)
        statement.setLong(4, id.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then readGeneration(rows)
          else throw new IllegalStateException("Generation completion returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val markFailedSql =
    """
      |UPDATE message_generations
      |SET status = 'failed',
      |    assistant_message_id = NULL,
      |    provider = ?,
      |    model_name = ?,
      |    failure_code = ?,
      |    failure_message = ?,
      |    failure_retryable = ?,
      |    updated_at = CURRENT_TIMESTAMP
      |WHERE id = ?
      |RETURNING id, conversation_id, user_message_id, assistant_message_id,
      |          client_request_id, status, provider, model_name,
      |          failure_code, failure_message, failure_retryable, attempts,
      |          created_at, updated_at
      |""".stripMargin

  def markFailed(
    connection: Connection,
    id: MessageGenerationId,
    failure: ModelProviderFailure
  ): IO[MessageGeneration] =
    IO.blocking {
      val statement = connection.prepareStatement(markFailedSql)
      try
        statement.setString(1, ModelProviderName.toString(failure.provider))
        statement.setString(2, failure.model.value)
        statement.setString(3, GenerationFailureCode.toString(failure.code))
        statement.setString(4, failure.publicMessage.value)
        statement.setBoolean(5, failure.retryable)
        statement.setLong(6, id.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then readGeneration(rows)
          else throw new IllegalStateException("Generation failure update returned no row")
        finally rows.close()
      finally statement.close()
    }

  private def readGeneration(rows: ResultSet): MessageGeneration =
    val rawAssistantMessageId = rows.getLong("assistant_message_id")
    val assistantMessageId =
      if rows.wasNull() then None
      else Some(parseStored("assistant_message_id", rawAssistantMessageId)(MessageId.fromLong))

    MessageGeneration(
      id = parseStored("id", rows.getLong("id"))(MessageGenerationId.fromLong),
      conversationId = parseStored("conversation_id", rows.getLong("conversation_id"))(
        ConversationId.fromLong
      ),
      userMessageId = parseStored("user_message_id", rows.getLong("user_message_id"))(
        MessageId.fromLong
      ),
      assistantMessageId = assistantMessageId,
      clientRequestId = parseStored("client_request_id", rows.getObject("client_request_id").toString)(ClientRequestId.fromString),
      status = parseStored("status", rows.getString("status"))(MessageGenerationStatus.fromString),
      provider = Option(rows.getString("provider")).map(raw =>
        parseStored("provider", raw)(ModelProviderName.fromString)
      ),
      model = Option(rows.getString("model_name")).map(raw =>
        parseStored("model_name", raw)(ModelName.fromString)
      ),
      failureCode = Option(rows.getString("failure_code")).map(raw =>
        parseStored("failure_code", raw)(GenerationFailureCode.fromString)
      ),
      failureMessage = Option(rows.getString("failure_message")).map(raw =>
        parseStored("failure_message", raw)(GenerationFailureMessage.fromString)
      ),
      failureRetryable = rows.getBoolean("failure_retryable"),
      attempts = parseStored("attempts", rows.getInt("attempts"))(GenerationAttemptCount.fromInt),
      createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant),
      updatedAt = Timestamp.fromInstant(rows.getTimestamp("updated_at").toInstant)
    )

  private def parseStored[Value](
    columnName: String,
    rawValue: String
  )(parse: String => Either[String, Value]): Value =
    parse(rawValue).fold(
      error => throw new IllegalStateException(s"Invalid $columnName: $error"),
      identity
    )

  private def parseStored[Value](
    columnName: String,
    rawValue: Long
  )(parse: Long => Either[String, Value]): Value =
    parse(rawValue).fold(
      error => throw new IllegalStateException(s"Invalid $columnName: $error"),
      identity
    )

  private def parseStored[Value](
    columnName: String,
    rawValue: Int
  )(parse: Int => Either[String, Value]): Value =
    parse(rawValue).fold(
      error => throw new IllegalStateException(s"Invalid $columnName: $error"),
      identity
    )
