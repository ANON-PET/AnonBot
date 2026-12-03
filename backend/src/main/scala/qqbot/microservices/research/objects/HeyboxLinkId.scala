package qqbot.microservices.research.objects

import java.net.URI
import scala.util.Try

final case class HeyboxLinkId private (value: String)
object HeyboxLinkId:
  def fromSourceUrl(url: ResearchSourceUrl): Either[String, HeyboxLinkId] =
    if url.platform != ResearchPlatform.Heybox then Left("Not a 小黑盒 URL")
    else
      Try(URI.create(url.value)).toEither.left.map(_ => "Invalid 小黑盒 URL")
        .flatMap { uri =>
          val queryId = Option(uri.getRawQuery).toList.flatMap(_.split("&").toList)
            .find(_.startsWith("link_id=")).map(_.stripPrefix("link_id="))
          val pathParts = uri.getPath.split("/").toList.filter(_.nonEmpty)
          val pathId = pathParts match
            case "app" :: "bbs" :: "link" :: id :: Nil => Some(id)
            case "bbs" :: "post" :: id :: Nil => Some(id)
            case _ => None
          (queryId orElse pathId) match
            case Some(id) if id.matches("[A-Za-z0-9]{5,32}") => Right(HeyboxLinkId(id))
            case _ => Left("This 小黑盒 URL has no supported post ID")
        }
