package qqbot.microservices.research.objects

import qqbot.microservices.conversations.objects.MessageContent

final case class ResearchCommand(
  sourceUrl: ResearchSourceUrl,
  title: ResearchTitle,
  sourceText: ResearchSourceText
)

object ResearchCommand:
  private val commands = Set("/research", "/资料")
  val usage: String =
    "用法：\n/research\nhttps://平台链接\n标题\n需要整理的可见正文"

  def fromMessageContent(
    content: MessageContent
  ): Either[String, Option[ResearchCommand]] =
    val lines = content.value.linesIterator.toList
    lines.headOption.map(_.trim) match
      case Some(command) if commands.contains(command) =>
        parseCommand(lines.drop(1)).map(Some.apply)
      case _ => Right(None)

  private def parseCommand(lines: List[String]): Either[String, ResearchCommand] =
    lines match
      case rawUrl :: rawTitle :: rawText if rawText.nonEmpty =>
        for
          sourceUrl <- ResearchSourceUrl.fromString(rawUrl)
          title <- ResearchTitle.fromString(rawTitle)
          sourceText <- ResearchSourceText.fromString(rawText.mkString("\n"))
        yield ResearchCommand(sourceUrl, title, sourceText)
      case _ => Left(usage)
