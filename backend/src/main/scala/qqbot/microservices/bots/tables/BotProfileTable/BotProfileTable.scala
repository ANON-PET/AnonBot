package qqbot.microservices.bots.tables.BotProfileTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.BotStatus
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.bots.objects.{BotPersona, BotProfile}
import qqbot.microservices.bots.objects.{
  AvatarUrl,
  BotName,
  GroupRoleDescription,
  PersonaBackground,
  PersonalityDescription,
  SpeakingStyle,
  SystemPrompt
}
import qqbot.shared.model.Timestamp
import qqbot.microservices.templates.objects.BotTemplateId

import java.sql.{Connection, ResultSet, Types}

object BotProfileTable:
  private val insertSql =
    """
      |INSERT INTO bots (
      |  owner_id, template_id, name, avatar_url,
      |  persona_background, persona_personality, persona_speaking_style,
      |  persona_group_role, persona_system_prompt, status
      |)
      |VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
      |RETURNING id, owner_id, template_id, name, avatar_url,
      |          persona_background, persona_personality, persona_speaking_style,
      |          persona_group_role, persona_system_prompt, status, created_at
      |""".stripMargin

  def insert(
    connection: Connection,
    ownerId: UserId,
    templateId: Option[BotTemplateId],
    name: BotName,
    avatarUrl: Option[AvatarUrl],
    persona: BotPersona,
    status: BotStatus
  ): IO[BotProfile] =
    IO.blocking {
      val statement = connection.prepareStatement(insertSql)
      try
        statement.setLong(1, ownerId.value)
        templateId match
          case Some(value) => statement.setLong(2, value.value)
          case None        => statement.setNull(2, Types.BIGINT)
        statement.setString(3, name.value)
        avatarUrl match
          case Some(value) => statement.setString(4, value.value)
          case None        => statement.setNull(4, Types.VARCHAR)
        bindPersona(statement, startIndex = 5, persona)
        statement.setString(10, BotStatus.toString(status))
        val rows = statement.executeQuery()
        try
          if rows.next() then readBot(rows)
          else throw new IllegalStateException("Bot insert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val findByIdSql =
    """
      |SELECT id, owner_id, template_id, name, avatar_url,
      |       persona_background, persona_personality, persona_speaking_style,
      |       persona_group_role, persona_system_prompt, status, created_at
      |FROM bots
      |WHERE id = ?
      |""".stripMargin

  def findById(
    connection: Connection,
    id: BotId
  ): IO[Option[BotProfile]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByIdSql)
      try
        statement.setLong(1, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readBot(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val listByOwnerSql =
    """
      |SELECT id, owner_id, template_id, name, avatar_url,
      |       persona_background, persona_personality, persona_speaking_style,
      |       persona_group_role, persona_system_prompt, status, created_at
      |FROM bots
      |WHERE owner_id = ?
      |ORDER BY created_at DESC, id DESC
      |""".stripMargin

  def listByOwner(
    connection: Connection,
    ownerId: UserId
  ): IO[List[BotProfile]] =
    IO.blocking {
      val statement = connection.prepareStatement(listByOwnerSql)
      try
        statement.setLong(1, ownerId.value)
        val rows = statement.executeQuery()
        try
          Iterator
            .continually(rows.next())
            .takeWhile(identity)
            .map(_ => readBot(rows))
            .toList
        finally rows.close()
      finally statement.close()
    }

  private val updatePersonaSql =
    """
      |UPDATE bots
      |SET persona_background = ?,
      |    persona_personality = ?,
      |    persona_speaking_style = ?,
      |    persona_group_role = ?,
      |    persona_system_prompt = ?,
      |    status = 'ready'
      |WHERE id = ?
      |RETURNING id, owner_id, template_id, name, avatar_url,
      |          persona_background, persona_personality, persona_speaking_style,
      |          persona_group_role, persona_system_prompt, status, created_at
      |""".stripMargin

  def updatePersona(
    connection: Connection,
    id: BotId,
    persona: BotPersona
  ): IO[Option[BotProfile]] =
    IO.blocking {
      val statement = connection.prepareStatement(updatePersonaSql)
      try
        bindPersona(statement, startIndex = 1, persona)
        statement.setLong(6, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readBot(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val deleteByIdAndOwnerSql =
    "DELETE FROM bots WHERE id = ? AND owner_id = ?"

  def deleteByIdAndOwner(
    connection: Connection,
    id: BotId,
    ownerId: UserId
  ): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(deleteByIdAndOwnerSql)
      try
        statement.setLong(1, id.value)
        statement.setLong(2, ownerId.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private def bindPersona(
    statement: java.sql.PreparedStatement,
    startIndex: Int,
    persona: BotPersona
  ): Unit =
    statement.setString(startIndex, persona.background.value)
    statement.setString(startIndex + 1, persona.personality.value)
    statement.setString(startIndex + 2, persona.speakingStyle.value)
    statement.setString(startIndex + 3, persona.groupRole.value)
    statement.setString(startIndex + 4, persona.systemPrompt.value)

  private def readBot(rows: ResultSet): BotProfile =
    val rawTemplateId = rows.getLong("template_id")
    val templateId =
      if rows.wasNull() then None
      else Some(readStored("template_id", rawTemplateId)(BotTemplateId.fromLong))

    BotProfile(
      id = readStored("id", rows.getLong("id"))(BotId.fromLong),
      ownerId = readStored("owner_id", rows.getLong("owner_id"))(UserId.fromLong),
      templateId = templateId,
      name = readStored("name", rows.getString("name"))(BotName.fromString),
      avatarUrl = Option(rows.getString("avatar_url"))
        .map(raw => readStored("avatar_url", raw)(AvatarUrl.fromString)),
      persona = BotPersona(
        background = readStored(
          "persona_background",
          rows.getString("persona_background")
        )(PersonaBackground.fromString),
        personality = readStored(
          "persona_personality",
          rows.getString("persona_personality")
        )(PersonalityDescription.fromString),
        speakingStyle = readStored(
          "persona_speaking_style",
          rows.getString("persona_speaking_style")
        )(SpeakingStyle.fromString),
        groupRole = readStored(
          "persona_group_role",
          rows.getString("persona_group_role")
        )(GroupRoleDescription.fromString),
        systemPrompt = readStored(
          "persona_system_prompt",
          rows.getString("persona_system_prompt")
        )(SystemPrompt.fromString)
      ),
      status = BotStatus
        .fromString(rows.getString("status"))
        .fold(error => throw new IllegalStateException(error), identity),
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
