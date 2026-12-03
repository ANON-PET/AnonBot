package qqbot.microservices.research

import munit.FunSuite
import qqbot.microservices.conversations.objects.MessageContent
import qqbot.microservices.research.objects.{
  BilibiliVideoId,
  HeyboxLinkId,
  ResearchCommand,
  ResearchPlatform,
  ResearchPreference,
  ResearchSearchQuery,
  ResearchTitle,
  InspectedResearchSource,
  ResearchSearchCommand,
  ResearchSourceUrl
}
import qqbot.microservices.research.utils.ResearchMetadataParser
import qqbot.microservices.research.utils.ResearchSourceMatcher

import java.nio.charset.StandardCharsets

final class ResearchSourceUrlSuite extends FunSuite:
  test("recognize a Bilibili video URL") {
    val source = ResearchSourceUrl
      .fromString("https://www.bilibili.com/video/BV1example")
      .toOption.getOrElse(fail("Expected a valid Bilibili URL"))
    assertEquals(source.platform, ResearchPlatform.Bilibili)
  }

  test("recognize a 小黑盒 URL") {
    val source = ResearchSourceUrl
      .fromString("https://api.xiaoheihe.cn/example")
      .toOption.getOrElse(fail("Expected a valid 小黑盒 URL"))
    assertEquals(source.platform, ResearchPlatform.Heybox)
  }

  test("public comment targets require a supported video or post identifier") {
    val video = ResearchSourceUrl.fromString("https://www.bilibili.com/video/BV1xx411c7mD/")
      .toOption.getOrElse(fail("Expected Bilibili video URL"))
    val article = ResearchSourceUrl.fromString("https://www.bilibili.com/read/cv123456")
      .toOption.getOrElse(fail("Expected Bilibili article URL"))
    val heyboxPost = ResearchSourceUrl.fromString("https://www.xiaoheihe.cn/app/bbs/link/12345678")
      .toOption.getOrElse(fail("Expected 小黑盒 post URL"))
    val heyboxOther = ResearchSourceUrl.fromString("https://www.xiaoheihe.cn/app/user/12345678")
      .toOption.getOrElse(fail("Expected 小黑盒 user URL"))
    assertEquals(BilibiliVideoId.fromSourceUrl(video).map(_.value), Right("BV1xx411c7mD"))
    assert(BilibiliVideoId.fromSourceUrl(article).isLeft)
    assertEquals(HeyboxLinkId.fromSourceUrl(heyboxPost).map(_.value), Right("12345678"))
    assert(HeyboxLinkId.fromSourceUrl(heyboxOther).isLeft)
  }

  test("recognize a Douyin short URL") {
    val source = ResearchSourceUrl
      .fromString("https://v.douyin.com/example")
      .toOption.getOrElse(fail("Expected a valid Douyin URL"))
    assertEquals(source.platform, ResearchPlatform.Douyin)
  }

  test("reject unsupported or insecure URLs") {
    assert(ResearchSourceUrl.fromString("http://www.bilibili.com/video/1").isLeft)
    assert(ResearchSourceUrl.fromString("https://example.com/video/1").isLeft)
  }

  test("normalize only the known Bilibili HTTP feed link") {
    val normalized = ResearchSourceUrl.fromFeedLink(
      "http://www.bilibili.com/video/BV1example?spm_id_from=feed"
    ).getOrElse(fail("Expected a Bilibili feed link"))
    assertEquals(
      normalized.value,
      "https://www.bilibili.com/video/BV1example?spm_id_from=feed"
    )
    assertEquals(ResearchSourceUrl.fromFeedLink("http://www.bilibili.com.evil.test/video/1"), None)
    assertEquals(ResearchSourceUrl.fromFeedLink("http://www.bilibili.com:8080/video/1"), None)
    assertEquals(ResearchSourceUrl.fromFeedLink("http://api.xiaoheihe.cn/example"), None)
  }

  test("daily discovery requires all query terms and removes repeated links") {
    val url = ResearchSourceUrl.fromString("https://www.bilibili.com/video/BV1example")
      .toOption.getOrElse(fail("Expected source URL"))
    val title = ResearchTitle.fromString("独立游戏 深度评测")
      .toOption.getOrElse(fail("Expected title"))
    val source = InspectedResearchSource(url, ResearchPlatform.Bilibili, title, None, None)
    val query = ResearchSearchQuery.fromString("独立游戏 深度评测")
      .toOption.getOrElse(fail("Expected query"))
    val preference = ResearchPreference.fromString("深度")
      .toOption.getOrElse(fail("Expected preference"))
    assertEquals(ResearchSourceMatcher.select(List(source, source), query, preference).length, 1)
    val unmatched = ResearchSearchQuery.fromString("独立游戏 竞速")
      .toOption.getOrElse(fail("Expected query"))
    assertEquals(ResearchSourceMatcher.select(List(source), unmatched, preference), Nil)
  }

  test("parse an explicit QQ research command") {
    val content = MessageContent.fromString(
      "/research\nhttps://www.bilibili.com/video/BV1example\n测试标题\n第一行正文\n第二行正文"
    ).toOption.getOrElse(fail("Expected valid message content"))
    val command = ResearchCommand.fromMessageContent(content)
      .toOption.flatten.getOrElse(fail("Expected a research command"))

    assertEquals(command.title.value, "测试标题")
    assertEquals(command.sourceText.value, "第一行正文\n第二行正文")
  }

  test("leave ordinary QQ messages to the normal conversation flow") {
    val content = MessageContent.fromString("帮我介绍一下你自己")
      .toOption.getOrElse(fail("Expected valid message content"))
    assertEquals(ResearchCommand.fromMessageContent(content), Right(None))
  }

  test("extract typed public metadata from HTML") {
    val sourceUrl = ResearchSourceUrl
      .fromString("https://www.bilibili.com/video/BV1example")
      .toOption.getOrElse(fail("Expected a valid source URL"))
    val html =
      """<html><head>
        |<meta property="og:title" content="测试视频">
        |<meta property="og:description" content="视频简介">
        |<meta name="author" content="测试UP主">
        |</head></html>""".stripMargin.getBytes(StandardCharsets.UTF_8)

    val result = ResearchMetadataParser.parse(sourceUrl, html)
      .toOption.getOrElse(fail("Expected parsed metadata"))
    assertEquals(result.title.value, "测试视频")
    assertEquals(result.description.map(_.value), Some("视频简介"))
    assertEquals(result.author.map(_.value), Some("测试UP主"))
  }

  test("build a platform search handoff from a QQ command") {
    val content = MessageContent.fromString("/search bilibili Scala 3")
      .toOption.getOrElse(fail("Expected valid message content"))
    val command = ResearchSearchCommand.fromMessageContent(content)
      .toOption.flatten.getOrElse(fail("Expected a search command"))

    assertEquals(command.platform, ResearchPlatform.Bilibili)
    assert(
      ResearchSearchCommand.response(command)
        .contains("https://search.bilibili.com/all?keyword=Scala%203")
    )
  }
