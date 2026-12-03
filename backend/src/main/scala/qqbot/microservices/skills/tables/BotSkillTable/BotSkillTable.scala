package qqbot.microservices.skills.tables.BotSkillTable

import cats.effect.IO
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.skills.objects.SkillType
import qqbot.microservices.skills.objects.BotSkillId
import qqbot.microservices.skills.objects.BotSkill
import qqbot.microservices.skills.objects.{
  SkillInstructions,
  SkillName
}

import java.sql.{Connection, ResultSet}

object BotSkillTable:
  private val insertSql =
    """
      |INSERT INTO bot_skills (bot_id, name, skill_type, instructions, enabled)
      |VALUES (?, ?, ?, ?, ?)
      |RETURNING id, bot_id, name, skill_type, instructions, enabled
      |""".stripMargin

  def insert(
    connection: Connection,
    botId: BotId,
    name: SkillName,
    skillType: SkillType,
    instructions: SkillInstructions,
    enabled: Boolean
  ): IO[BotSkill] =
    IO.blocking {
      val statement = connection.prepareStatement(insertSql)
      try
        statement.setLong(1, botId.value)
        statement.setString(2, name.value)
        statement.setString(3, SkillType.toString(skillType))
        statement.setString(4, instructions.value)
        statement.setBoolean(5, enabled)
        val rows = statement.executeQuery()
        try
          if rows.next() then readSkill(rows)
          else throw new IllegalStateException("Skill insert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val findByIdSql =
    """
      |SELECT id, bot_id, name, skill_type, instructions, enabled
      |FROM bot_skills
      |WHERE id = ?
      |""".stripMargin

  def findById(
    connection: Connection,
    id: BotSkillId
  ): IO[Option[BotSkill]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByIdSql)
      try
        statement.setLong(1, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readSkill(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val findByBotIdAndNameSql =
    """
      |SELECT id, bot_id, name, skill_type, instructions, enabled
      |FROM bot_skills
      |WHERE bot_id = ? AND name = ?
      |""".stripMargin

  def findByBotIdAndName(
    connection: Connection,
    botId: BotId,
    name: SkillName
  ): IO[Option[BotSkill]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByBotIdAndNameSql)
      try
        statement.setLong(1, botId.value)
        statement.setString(2, name.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readSkill(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val listByBotIdSql =
    """
      |SELECT id, bot_id, name, skill_type, instructions, enabled
      |FROM bot_skills
      |WHERE bot_id = ?
      |ORDER BY id
      |""".stripMargin

  def listByBotId(
    connection: Connection,
    botId: BotId
  ): IO[List[BotSkill]] =
    IO.blocking {
      val statement = connection.prepareStatement(listByBotIdSql)
      try
        statement.setLong(1, botId.value)
        val rows = statement.executeQuery()
        try
          Iterator
            .continually(rows.next())
            .takeWhile(identity)
            .map(_ => readSkill(rows))
            .toList
        finally rows.close()
      finally statement.close()
    }

  private val updateEnabledSql =
    """
      |UPDATE bot_skills
      |SET enabled = ?
      |WHERE id = ?
      |RETURNING id, bot_id, name, skill_type, instructions, enabled
      |""".stripMargin

  def updateEnabled(
    connection: Connection,
    id: BotSkillId,
    enabled: Boolean
  ): IO[Option[BotSkill]] =
    IO.blocking {
      val statement = connection.prepareStatement(updateEnabledSql)
      try
        statement.setBoolean(1, enabled)
        statement.setLong(2, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readSkill(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private def readSkill(rows: ResultSet): BotSkill =
    BotSkill(
      id = readStored("id", rows.getLong("id"))(BotSkillId.fromLong),
      botId = readStored("bot_id", rows.getLong("bot_id"))(BotId.fromLong),
      name = readStored("name", rows.getString("name"))(SkillName.fromString),
      skillType = SkillType
        .fromString(rows.getString("skill_type"))
        .fold(error => throw new IllegalStateException(error), identity),
      instructions = readStored("instructions", rows.getString("instructions"))(
        SkillInstructions.fromString
      ),
      enabled = rows.getBoolean("enabled")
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
