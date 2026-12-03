package qqbot.microservices.bots.utils

import io.circe.parser.parse
import qqbot.microservices.bots.objects.BotPersona

private[bots] object PersonaDraftDecoder:
  def decode(raw: String): Either[String, BotPersona] =
    val jsonText = stripCodeFence(raw.trim)
    parse(jsonText)
      .left.map(_.getMessage)
      .flatMap(_.as[BotPersona].left.map(_.getMessage))

  private def stripCodeFence(raw: String): String =
    if raw.startsWith("```") && raw.endsWith("```") then
      raw.linesIterator.toList.drop(1).dropRight(1).mkString("\n").trim
    else raw
