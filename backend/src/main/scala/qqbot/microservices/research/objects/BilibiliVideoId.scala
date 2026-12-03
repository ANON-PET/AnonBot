package qqbot.microservices.research.objects

import java.net.URI
import scala.util.Try

final case class BilibiliVideoId private (value: String)
object BilibiliVideoId:
  def fromSourceUrl(url: ResearchSourceUrl): Either[String, BilibiliVideoId] =
    if url.platform != ResearchPlatform.Bilibili then Left("Not a Bilibili URL")
    else
      Try(URI.create(url.value)).toEither.left.map(_ => "Invalid Bilibili URL")
        .flatMap(uri =>
          uri.getPath.split("/").toList.filter(_.nonEmpty) match
            case "video" :: id :: Nil if id.matches("BV[0-9A-Za-z]{10}") => Right(BilibiliVideoId(id))
            case _ => Left("Only Bilibili video URLs can receive comments")
        )
