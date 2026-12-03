package qqbot.microservices.research.objects

import qqbot.microservices.conversations.objects.MessageContent

final case class ResearchDiscoverCommand(
  platform: ResearchPlatform,
  query: ResearchSearchQuery,
  preference: ResearchPreference
)

object ResearchDiscoverCommand:
  val usage: String = "用法：/find bilibili|heybox 关键词 [| 偏好词]"

  def fromMessageContent(
    content: MessageContent
  ): Either[String, Option[ResearchDiscoverCommand]] =
    val parts = content.value.trim.split("\\s+", 3).toList
    parts match
      case command :: _ if command != "/find" && command != "/发现" =>
        Right(None)
      case _ :: rawPlatform :: rawCriteria :: Nil =>
        val criteria = rawCriteria.split("\\|", 2).toList
        val rawQuery = criteria.headOption.getOrElse("")
        val rawPreference = criteria.drop(1).headOption.getOrElse("")
        for
          platform <- ResearchPlatform.fromString(rawPlatform)
          _ <- if platform == ResearchPlatform.Douyin then Left(usage) else Right(())
          query <- ResearchSearchQuery.fromString(rawQuery)
          preference <- ResearchPreference.fromString(rawPreference)
        yield Some(ResearchDiscoverCommand(platform, query, preference))
      case _ => Left(usage)
