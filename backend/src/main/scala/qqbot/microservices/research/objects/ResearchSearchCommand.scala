package qqbot.microservices.research.objects

import qqbot.microservices.conversations.objects.MessageContent

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

final case class ResearchSearchCommand(
  platform: ResearchPlatform,
  query: ResearchSearchQuery
)

object ResearchSearchCommand:
  val usage: String = "用法：/search bilibili|heybox|douyin 关键词"

  def fromMessageContent(
    content: MessageContent
  ): Either[String, Option[ResearchSearchCommand]] =
    val parts = content.value.trim.split("\\s+", 3).toList
    parts match
      case command :: _ if command != "/search" && command != "/搜索" =>
        Right(None)
      case _ :: rawPlatform :: rawQuery :: Nil =>
        for
          platform <- ResearchPlatform.fromString(rawPlatform)
          query <- ResearchSearchQuery.fromString(rawQuery)
        yield Some(ResearchSearchCommand(platform, query))
      case _ => Left(usage)

  def response(command: ResearchSearchCommand): String =
    val encoded = URLEncoder.encode(
      command.query.value,
      StandardCharsets.UTF_8
    ).replace("+", "%20")
    command.platform match
      case ResearchPlatform.Bilibili =>
        s"B站搜索：${command.query.value}\nhttps://search.bilibili.com/all?keyword=$encoded\n\n选择结果后可用 /research 提交链接和可见内容。"
      case ResearchPlatform.Douyin =>
        s"抖音搜索：${command.query.value}\nhttps://www.douyin.com/search/$encoded?type=video\n\n请在本机已登录浏览器中打开；系统不会读取 Cookie。"
      case ResearchPlatform.Heybox =>
        s"请在小黑盒客户端搜索：${command.query.value}\n当前没有稳定公开的资讯 Web 搜索入口，不会伪造搜索结果。"
