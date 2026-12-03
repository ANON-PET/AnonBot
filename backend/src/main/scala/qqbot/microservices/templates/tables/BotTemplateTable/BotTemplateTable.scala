package qqbot.microservices.templates.tables.BotTemplateTable

import cats.effect.IO
import qqbot.microservices.bots.objects.BotPersona
import qqbot.microservices.bots.objects.{
  GroupRoleDescription,
  PersonaBackground,
  PersonalityDescription,
  SpeakingStyle,
  SystemPrompt
}
import qqbot.microservices.templates.objects.TemplateCategory
import qqbot.microservices.templates.objects.BotTemplateId
import qqbot.microservices.templates.objects.BotTemplate
import qqbot.microservices.templates.objects.{PreviewImageUrl, TemplateDescription, TemplateName}

import java.sql.{Connection, ResultSet}

object BotTemplateTable:
  private val findByIdSql =
    """
      |SELECT id, name, description, preview_image_url, category,
      |       persona_background, persona_personality, persona_speaking_style,
      |       persona_group_role, persona_system_prompt
      |FROM bot_templates
      |WHERE id = ?
      |""".stripMargin

  def findById(
    connection: Connection,
    id: BotTemplateId
  ): IO[Option[BotTemplate]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByIdSql)
      try
        statement.setLong(1, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readTemplate(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val listAllSql =
    """
      |SELECT id, name, description, preview_image_url, category,
      |       persona_background, persona_personality, persona_speaking_style,
      |       persona_group_role, persona_system_prompt
      |FROM bot_templates
      |ORDER BY id
      |""".stripMargin

  def listAll(connection: Connection): IO[List[BotTemplate]] =
    IO.blocking {
      val statement = connection.prepareStatement(listAllSql)
      try
        val rows = statement.executeQuery()
        try
          Iterator
            .continually(rows.next())
            .takeWhile(identity)
            .map(_ => readTemplate(rows))
            .toList
        finally rows.close()
      finally statement.close()
    }

  private def readTemplate(rows: ResultSet): BotTemplate =
    BotTemplate(
      id = readStored("id", rows.getLong("id"))(BotTemplateId.fromLong),
      name = readStored("name", rows.getString("name"))(TemplateName.fromString),
      description = readStored("description", rows.getString("description"))(
        TemplateDescription.fromString
      ),
      previewImageUrl = Option(rows.getString("preview_image_url"))
        .map(raw => readStored("preview_image_url", raw)(PreviewImageUrl.fromString)),
      category = TemplateCategory
        .fromString(rows.getString("category"))
        .fold(error => throw new IllegalStateException(error), identity),
      defaultPersona = BotPersona(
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
