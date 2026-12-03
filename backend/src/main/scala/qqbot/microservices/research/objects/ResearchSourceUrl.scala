package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

import java.net.URI
import scala.util.Try

final case class ResearchSourceUrl private (
  value: String,
  platform: ResearchPlatform
)

object ResearchSourceUrl:
  def fromFeedLink(raw: String): Option[ResearchSourceUrl] =
    Try(URI.create(raw.trim)).toOption.flatMap { uri =>
      val isBilibiliVideo =
        uri.getScheme == "http" &&
          Option(uri.getHost).exists(_.equalsIgnoreCase("www.bilibili.com")) &&
          uri.getPort == -1 && uri.getRawUserInfo == null &&
          Option(uri.getPath).exists(_.startsWith("/video/"))
      val normalized = if isBilibiliVideo then
        Try(new URI(
          "https", null, "www.bilibili.com", -1,
          uri.getPath, uri.getQuery, uri.getFragment
        ).toASCIIString).toOption
      else Some(raw)
      normalized.flatMap(value => fromString(value).toOption)
    }

  def fromString(raw: String): Either[String, ResearchSourceUrl] =
    val normalized = raw.trim
    if normalized.length > 2048 then Left("Research source URL is too long")
    else
      Try(URI.create(normalized)).toEither
        .left.map(_ => "Research source URL is invalid")
        .flatMap { uri =>
          val scheme = Option(uri.getScheme).map(_.toLowerCase)
          val host = Option(uri.getHost).map(_.toLowerCase)
          if scheme != Some("https") then Left("Research source URL must use HTTPS")
          else
            host.flatMap(platformForHost) match
              case Some(platform) => Right(ResearchSourceUrl(uri.toASCIIString, platform))
              case None => Left("Only Bilibili, 小黑盒 and Douyin links are supported")
        }

  private def platformForHost(host: String): Option[ResearchPlatform] =
    if host == "b23.tv" || host == "bilibili.com" || host.endsWith(".bilibili.com") then
      Some(ResearchPlatform.Bilibili)
    else if host == "xiaoheihe.cn" || host.endsWith(".xiaoheihe.cn") then
      Some(ResearchPlatform.Heybox)
    else if host == "douyin.com" || host.endsWith(".douyin.com") then
      Some(ResearchPlatform.Douyin)
    else None

  given Encoder[ResearchSourceUrl] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchSourceUrl] = Decoder.decodeString.emap(fromString)
