package qqbot.microservices.research.api

import cats.effect.IO
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import org.jsoup.parser.Parser
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.*
import qqbot.microservices.research.objects.apiTypes.DiscoverResearchSourcesResponse
import qqbot.microservices.research.utils.ResearchSourceMatcher
import qqbot.shared.model.BackendError

import java.net.{URI, URLEncoder}
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.nio.charset.StandardCharsets
import java.sql.Connection
import java.time.Duration
import scala.jdk.CollectionConverters.*
import scala.util.Try

final case class DiscoverResearchSourcesMessage(
  trustedUserId: UserId,
  platform: ResearchPlatform,
  query: ResearchSearchQuery,
  preference: ResearchPreference
) extends APIMessage[DiscoverResearchSourcesResponse]:
  override def plan(_connection: Connection): IO[DiscoverResearchSourcesResponse] =
    platform match
      case ResearchPlatform.Douyin =>
        IO.raiseError(BackendError.Validation("自动发现首版只支持 B站和小黑盒"))
      case ResearchPlatform.Bilibili | ResearchPlatform.Heybox =>
        for
          endpoint <- IO.fromEither(feedEndpoint)
          xml <- fetchFeed(endpoint)
          sources = parseFeed(xml)
          _ <- IO.raiseWhen(sources.isEmpty)(
            BackendError.Conflict("订阅源没有可识别的平台链接；请检查 RSSHub 路由或改用平台搜索")
          )
        yield DiscoverResearchSourcesResponse(
          ResearchSourceMatcher.select(sources, query, preference)
        )

  private def feedEndpoint: Either[BackendError, URI] =
    val base = sys.env.getOrElse("QQBOT_RSSHUB_BASE_URL", "https://rsshub.app")
    Try(URI.create(base)).toEither
      .left.map(_ => BackendError.Validation("RSSHub 地址无效"))
      .flatMap { uri =>
        val host = Option(uri.getHost).map(_.toLowerCase).getOrElse("")
        val validScheme = uri.getScheme == "https" ||
          (uri.getScheme == "http" && Set("127.0.0.1", "localhost").contains(host))
        if !validScheme || host.isEmpty || uri.getRawUserInfo != null ||
            uri.getRawQuery != null || uri.getRawFragment != null then
          Left(BackendError.Validation("RSSHub 必须使用 HTTPS，或本机 HTTP 地址"))
        else
          val path = platform match
            case ResearchPlatform.Bilibili =>
              val encoded = URLEncoder.encode(query.value, StandardCharsets.UTF_8)
                .replace("+", "%20")
              s"/bilibili/vsearch/$encoded/pubdate/noembed"
            case ResearchPlatform.Heybox => "/xiaoheihe/news"
            case ResearchPlatform.Douyin => ""
          Right(URI.create(base.stripSuffix("/") + path))
      }

  private def fetchFeed(endpoint: URI): IO[String] =
    IO.blocking {
      val request = HttpRequest.newBuilder(endpoint)
        .timeout(Duration.ofSeconds(15))
        .header("Accept", "application/rss+xml,application/atom+xml,application/xml")
        .header("User-Agent", "AnonBotResearch/0.1")
        .GET().build()
      val response = DiscoverResearchSourcesMessage.client.send(
        request,
        HttpResponse.BodyHandlers.ofInputStream()
      )
      val stream = response.body()
      try
        if response.statusCode() != 200 then
          throw BackendError.Conflict(
            s"RSSHub 返回 HTTP ${response.statusCode()}；可切换可用镜像或本机 RSSHub，或打开平台搜索"
          )
        val bytes = stream.readNBytes(DiscoverResearchSourcesMessage.MaxFeedBytes + 1)
        if bytes.length > DiscoverResearchSourcesMessage.MaxFeedBytes then
          throw BackendError.Conflict("资料源内容超过 1 MB")
        new String(bytes, StandardCharsets.UTF_8)
      finally stream.close()
    }.handleErrorWith {
      case error: BackendError => IO.raiseError(error)
      case _ => IO.raiseError(
        BackendError.Conflict("RSSHub 无法连接或超时；请检查网络、切换镜像或本机 RSSHub，或打开平台搜索")
      )
    }

  private def parseFeed(xml: String): List[InspectedResearchSource] =
    val document = Jsoup.parse(xml, "", Parser.xmlParser())
    val entries = (document.getElementsByTag("item").asScala ++
      document.getElementsByTag("entry").asScala).take(30)
    entries.toList.flatMap(parseEntry)

  private def parseEntry(entry: Element): Option[InspectedResearchSource] =
    val rawLink = Option(entry.selectFirst("link")).map { link =>
      if link.hasAttr("href") then link.attr("href") else link.text()
    }
    val rawTitle = Option(entry.selectFirst("title")).map(_.text())
    for
      link <- rawLink
      sourceUrl <- ResearchSourceUrl.fromFeedLink(link)
      if sourceUrl.platform == platform
      title <- rawTitle.flatMap(ResearchTitle.fromString(_).toOption)
    yield
      val rawDescription = Option(entry.selectFirst("description"))
        .orElse(Option(entry.selectFirst("summary")))
        .map(element => Jsoup.parse(element.text()).text().take(2000))
      val rawAuthor = Option(entry.selectFirst("author")).map(_.text())
      InspectedResearchSource(
        sourceUrl = sourceUrl,
        platform = sourceUrl.platform,
        title = title,
        description = rawDescription.flatMap(ResearchDescription.fromString(_).toOption),
        author = rawAuthor.flatMap(ResearchAuthorName.fromString(_).toOption)
      )

object DiscoverResearchSourcesMessage:
  private val MaxFeedBytes = 1024 * 1024
  private val client = HttpClient.newBuilder()
    .connectTimeout(Duration.ofSeconds(5))
    .followRedirects(HttpClient.Redirect.NEVER)
    .build()
