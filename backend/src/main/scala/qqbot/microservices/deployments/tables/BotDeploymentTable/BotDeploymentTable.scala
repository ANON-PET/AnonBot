package qqbot.microservices.deployments.tables.BotDeploymentTable

import cats.effect.IO
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.objects.{ChatPlatform, DeploymentStatus}
import qqbot.microservices.deployments.objects.DeploymentId
import qqbot.microservices.deployments.objects.BotDeployment
import qqbot.microservices.deployments.objects.{
  ConnectorTokenHash,
  ConnectionAttemptCount,
  DeploymentErrorMessage,
  ExternalBotId
}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet, Types}

object BotDeploymentTable:
  private val hasOwnedOneBotDeploymentSql =
    """
      |SELECT EXISTS (
      |  SELECT 1 FROM bot_deployments d JOIN bots b ON b.id = d.bot_id
      |  WHERE b.owner_id = ? AND d.platform = 'onebot_v11'
      |)
      |""".stripMargin

  def hasOwnedOneBotDeployment(connection: Connection, ownerId: UserId): IO[Boolean] = IO.blocking {
    val statement = connection.prepareStatement(hasOwnedOneBotDeploymentSql)
    try
      statement.setLong(1, ownerId.value)
      val rows = statement.executeQuery()
      try rows.next() && rows.getBoolean(1)
      finally rows.close()
    finally statement.close()
  }

  private val isOwnedOneBotAccountSql =
    """
      |SELECT EXISTS (
      |  SELECT 1 FROM bot_deployments d
      |  JOIN bots b ON b.id = d.bot_id
      |  WHERE b.owner_id = ? AND d.platform = 'onebot_v11' AND d.external_bot_id = ?
      |)
      |""".stripMargin

  def isOwnedOneBotAccount(connection: Connection, ownerId: UserId, account: OneBotUserId): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(isOwnedOneBotAccountSql)
      try
        statement.setLong(1, ownerId.value)
        statement.setString(2, account.value.toString)
        val rows = statement.executeQuery()
        try rows.next() && rows.getBoolean(1)
        finally rows.close()
      finally statement.close()
    }

  private val insertSql =
    """
      |INSERT INTO bot_deployments (
      |  bot_id, platform, external_bot_id, authorized_requester_id,
      |  status, last_error, connector_token_hash
      |)
      |VALUES (?, ?, ?, ?, ?, ?, ?)
      |RETURNING id, bot_id, platform, external_bot_id,
      |          authorized_requester_id, status, last_error,
      |          last_connected_at, last_disconnected_at, last_event_at,
      |          connection_attempts,
      |          created_at, updated_at
      |""".stripMargin

  def insert(
    connection: Connection,
    botId: BotId,
    platform: ChatPlatform,
    externalBotId: Option[ExternalBotId],
    authorizedRequesterId: Option[OneBotUserId],
    status: DeploymentStatus,
    connectorTokenHash: Option[ConnectorTokenHash]
  ): IO[BotDeployment] =
    IO.blocking {
      val statement = connection.prepareStatement(insertSql)
      try
        statement.setLong(1, botId.value)
        statement.setString(2, ChatPlatform.toString(platform))
        externalBotId match
          case Some(value) => statement.setString(3, value.value)
          case None        => statement.setNull(3, Types.VARCHAR)
        authorizedRequesterId match
          case Some(value) => statement.setLong(4, value.value)
          case None        => statement.setNull(4, Types.BIGINT)
        statement.setString(5, DeploymentStatus.toString(status))
        statement.setNull(6, Types.VARCHAR)
        connectorTokenHash match
          case Some(value) => statement.setString(7, value.value)
          case None        => statement.setNull(7, Types.VARCHAR)
        val rows = statement.executeQuery()
        try
          if rows.next() then readDeployment(rows)
          else throw new IllegalStateException("Deployment insert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val findByConnectorTokenHashSql =
    """
      |SELECT id, bot_id, platform, external_bot_id, authorized_requester_id,
      |       status, last_error,
      |       last_connected_at, last_disconnected_at, last_event_at,
      |       connection_attempts,
      |       created_at, updated_at
      |FROM bot_deployments
      |WHERE connector_token_hash = ? AND platform = 'onebot_v11'
      |""".stripMargin

  def findByConnectorTokenHash(
    connection: Connection,
    tokenHash: ConnectorTokenHash
  ): IO[Option[BotDeployment]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByConnectorTokenHashSql)
      try
        statement.setString(1, tokenHash.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readDeployment(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val updateStatusIfConnectorTokenMatchesSql =
    """
      |UPDATE bot_deployments
      |SET status = ?,
      |    last_error = CASE
      |      WHEN ? = 'running' THEN NULL
      |      ELSE COALESCE(?, last_error)
      |    END,
      |    last_connected_at = CASE
      |      WHEN ? = 'running' THEN CURRENT_TIMESTAMP
      |      ELSE last_connected_at
      |    END,
      |    last_disconnected_at = CASE
      |      WHEN ? = 'stopped' THEN CURRENT_TIMESTAMP
      |      ELSE last_disconnected_at
      |    END,
      |    connection_attempts = connection_attempts + CASE
      |      WHEN ? = 'running' THEN 1 ELSE 0
      |    END,
      |    updated_at = CURRENT_TIMESTAMP
      |WHERE id = ? AND connector_token_hash = ?
      |RETURNING id, bot_id, platform, external_bot_id, authorized_requester_id,
      |          status, last_error,
      |          last_connected_at, last_disconnected_at, last_event_at,
      |          connection_attempts,
      |          created_at, updated_at
      |""".stripMargin

  def updateStatusIfConnectorTokenMatches(
    connection: Connection,
    id: DeploymentId,
    tokenHash: ConnectorTokenHash,
    status: DeploymentStatus,
    lastError: Option[DeploymentErrorMessage]
  ): IO[Option[BotDeployment]] =
    IO.blocking {
      val statement = connection.prepareStatement(
        updateStatusIfConnectorTokenMatchesSql
      )
      try
        val storedStatus = DeploymentStatus.toString(status)
        statement.setString(1, storedStatus)
        statement.setString(2, storedStatus)
        lastError match
          case Some(value) => statement.setString(3, value.value)
          case None        => statement.setNull(3, Types.VARCHAR)
        statement.setString(4, storedStatus)
        statement.setString(5, storedStatus)
        statement.setString(6, storedStatus)
        statement.setLong(7, id.value)
        statement.setString(8, tokenHash.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readDeployment(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val replaceConnectorTokenSql =
    """
      |UPDATE bot_deployments
      |SET connector_token_hash = ?,
      |    status = 'pending',
      |    last_error = NULL,
      |    updated_at = CURRENT_TIMESTAMP
      |WHERE id = ? AND platform = 'onebot_v11'
      |RETURNING id, bot_id, platform, external_bot_id, authorized_requester_id,
      |          status, last_error,
      |          last_connected_at, last_disconnected_at, last_event_at,
      |          connection_attempts,
      |          created_at, updated_at
      |""".stripMargin

  def replaceConnectorToken(
    connection: Connection,
    id: DeploymentId,
    tokenHash: ConnectorTokenHash
  ): IO[Option[BotDeployment]] =
    IO.blocking {
      val statement = connection.prepareStatement(replaceConnectorTokenSql)
      try
        statement.setString(1, tokenHash.value)
        statement.setLong(2, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readDeployment(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val findByIdSql =
    """
      |SELECT id, bot_id, platform, external_bot_id, authorized_requester_id,
      |       status, last_error,
      |       last_connected_at, last_disconnected_at, last_event_at,
      |       connection_attempts,
      |       created_at, updated_at
      |FROM bot_deployments
      |WHERE id = ?
      |""".stripMargin

  def findById(
    connection: Connection,
    id: DeploymentId
  ): IO[Option[BotDeployment]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByIdSql)
      try
        statement.setLong(1, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readDeployment(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val deleteByIdSql =
    "DELETE FROM bot_deployments WHERE id = ?"

  def deleteById(connection: Connection, id: DeploymentId): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(deleteByIdSql)
      try
        statement.setLong(1, id.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private val findByBotIdAndPlatformSql =
    """
      |SELECT id, bot_id, platform, external_bot_id, authorized_requester_id,
      |       status, last_error,
      |       last_connected_at, last_disconnected_at, last_event_at,
      |       connection_attempts,
      |       created_at, updated_at
      |FROM bot_deployments
      |WHERE bot_id = ? AND platform = ?
      |""".stripMargin

  def findByBotIdAndPlatform(
    connection: Connection,
    botId: BotId,
    platform: ChatPlatform
  ): IO[Option[BotDeployment]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByBotIdAndPlatformSql)
      try
        statement.setLong(1, botId.value)
        statement.setString(2, ChatPlatform.toString(platform))
        val rows = statement.executeQuery()
        try if rows.next() then Some(readDeployment(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val findByPlatformAndExternalBotIdSql =
    """
      |SELECT id, bot_id, platform, external_bot_id, authorized_requester_id,
      |       status, last_error,
      |       last_connected_at, last_disconnected_at, last_event_at,
      |       connection_attempts,
      |       created_at, updated_at
      |FROM bot_deployments
      |WHERE platform = ? AND external_bot_id = ?
      |""".stripMargin

  def findByPlatformAndExternalBotId(
    connection: Connection,
    platform: ChatPlatform,
    externalBotId: ExternalBotId
  ): IO[Option[BotDeployment]] =
    IO.blocking {
      val statement = connection.prepareStatement(
        findByPlatformAndExternalBotIdSql
      )
      try
        statement.setString(1, ChatPlatform.toString(platform))
        statement.setString(2, externalBotId.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readDeployment(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val listByBotIdSql =
    """
      |SELECT id, bot_id, platform, external_bot_id, authorized_requester_id,
      |       status, last_error,
      |       last_connected_at, last_disconnected_at, last_event_at,
      |       connection_attempts,
      |       created_at, updated_at
      |FROM bot_deployments
      |WHERE bot_id = ?
      |ORDER BY created_at DESC, id DESC
      |""".stripMargin

  def listByBotId(
    connection: Connection,
    botId: BotId
  ): IO[List[BotDeployment]] =
    IO.blocking {
      val statement = connection.prepareStatement(listByBotIdSql)
      try
        statement.setLong(1, botId.value)
        val rows = statement.executeQuery()
        try
          Iterator
            .continually(rows.next())
            .takeWhile(identity)
            .map(_ => readDeployment(rows))
            .toList
        finally rows.close()
      finally statement.close()
    }

  private val countActiveByBotIdSql =
    """
      |SELECT COUNT(*) AS active_count
      |FROM bot_deployments
      |WHERE bot_id = ? AND status IN ('starting', 'running')
      |""".stripMargin

  def countActiveByBotId(
    connection: Connection,
    botId: BotId
  ): IO[Int] =
    IO.blocking {
      val statement = connection.prepareStatement(countActiveByBotIdSql)
      try
        statement.setLong(1, botId.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then rows.getInt("active_count")
          else throw new IllegalStateException("Deployment count returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val markEventReceivedIfConnectorTokenMatchesSql =
    """
      |UPDATE bot_deployments
      |SET last_event_at = CURRENT_TIMESTAMP,
      |    last_error = NULL,
      |    updated_at = CURRENT_TIMESTAMP
      |WHERE id = ? AND connector_token_hash = ? AND status = 'running'
      |""".stripMargin

  def markEventReceivedIfConnectorTokenMatches(
    connection: Connection,
    id: DeploymentId,
    tokenHash: ConnectorTokenHash
  ): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(
        markEventReceivedIfConnectorTokenMatchesSql
      )
      try
        statement.setLong(1, id.value)
        statement.setString(2, tokenHash.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private val recordConnectorErrorIfTokenMatchesSql =
    """
      |UPDATE bot_deployments
      |SET last_error = ?,
      |    updated_at = CURRENT_TIMESTAMP
      |WHERE id = ? AND connector_token_hash = ?
      |""".stripMargin

  def recordConnectorErrorIfTokenMatches(
    connection: Connection,
    id: DeploymentId,
    tokenHash: ConnectorTokenHash,
    error: DeploymentErrorMessage
  ): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(
        recordConnectorErrorIfTokenMatchesSql
      )
      try
        statement.setString(1, error.value)
        statement.setLong(2, id.value)
        statement.setString(3, tokenHash.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private def readDeployment(rows: ResultSet): BotDeployment =
    BotDeployment(
      id = readStored("id", rows.getLong("id"))(DeploymentId.fromLong),
      botId = readStored("bot_id", rows.getLong("bot_id"))(BotId.fromLong),
      platform = ChatPlatform
        .fromString(rows.getString("platform"))
        .fold(error => throw new IllegalStateException(error), identity),
      externalBotId = Option(rows.getString("external_bot_id"))
        .map(raw => readStored("external_bot_id", raw)(ExternalBotId.fromString)),
      authorizedRequesterId =
        val value = rows.getLong("authorized_requester_id")
        if rows.wasNull() then None
        else Some(readStored("authorized_requester_id", value)(OneBotUserId.fromLong)),
      status = DeploymentStatus
        .fromString(rows.getString("status"))
        .fold(error => throw new IllegalStateException(error), identity),
      lastError = Option(rows.getString("last_error"))
        .map(raw => readStored("last_error", raw)(DeploymentErrorMessage.fromString)),
      lastConnectedAt = Option(rows.getTimestamp("last_connected_at"))
        .map(value => Timestamp.fromInstant(value.toInstant)),
      lastDisconnectedAt = Option(rows.getTimestamp("last_disconnected_at"))
        .map(value => Timestamp.fromInstant(value.toInstant)),
      lastEventAt = Option(rows.getTimestamp("last_event_at"))
        .map(value => Timestamp.fromInstant(value.toInstant)),
      connectionAttempts = readStored(
        "connection_attempts",
        rows.getInt("connection_attempts")
      )(ConnectionAttemptCount.fromInt),
      createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant),
      updatedAt = Timestamp.fromInstant(rows.getTimestamp("updated_at").toInstant)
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
    rawValue: Int
  )(parse: Int => Either[String, Value]): Value =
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
