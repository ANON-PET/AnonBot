package qqbot.microservices.research.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.{
  InspectedResearchSource,
  ResearchPlatform,
  ResearchSourceUrl
}
import qqbot.microservices.research.objects.apiTypes.InspectResearchSourceResponse
import qqbot.microservices.research.utils.ResearchMetadataParser
import qqbot.shared.model.BackendError

import java.net.{InetAddress, URI}
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.sql.Connection
import java.time.Duration

final case class InspectResearchSourceMessage(
  trustedUserId: UserId,
  sourceUrl: ResearchSourceUrl
) extends APIMessage[InspectResearchSourceResponse]:
  override def plan(_connection: Connection): IO[InspectResearchSourceResponse] =
    if sourceUrl.platform == ResearchPlatform.Douyin then
      IO.raiseError(
        BackendError.Validation(
          "抖音内容请在本机已登录浏览器中打开，再复制可见标题和正文；后端不会读取登录 Cookie"
        )
      )
    else
      fetch(sourceUrl, redirectsRemaining = 3)
        .flatMap { case (finalUrl, body) =>
          IO.fromEither(
            ResearchMetadataParser.parse(finalUrl, body)
              .left.map(BackendError.Validation.apply)
          )
        }
        .map(InspectResearchSourceResponse.apply)
        .handleErrorWith {
          case error: BackendError => IO.raiseError(error)
          case _ =>
            IO.raiseError(
              BackendError.Conflict(
                "公开页面暂时无法读取，请在浏览器中打开后手动复制可见内容"
              )
            )
        }

  private def fetch(
    currentUrl: ResearchSourceUrl,
    redirectsRemaining: Int
  ): IO[(ResearchSourceUrl, Array[Byte])] =
    for
      _ <- ensurePublicAddress(currentUrl)
      response <- IO.blocking {
        val request = HttpRequest.newBuilder(URI.create(currentUrl.value))
          .timeout(Duration.ofSeconds(10))
          .header("Accept", "text/html,application/xhtml+xml")
          .header("User-Agent", "AnonBotResearch/0.1 (+local course project)")
          .GET()
          .build()
        InspectResearchSourceMessage.client.send(
          request,
          HttpResponse.BodyHandlers.ofInputStream()
        )
      }
      result <- response.statusCode() match
        case status if status >= 200 && status < 300 =>
          readHtmlResponse(currentUrl, response)
        case 301 | 302 | 303 | 307 | 308 if redirectsRemaining > 0 =>
          IO.blocking(response.body().close()) *>
            followRedirect(currentUrl, response, redirectsRemaining)
        case _ =>
          IO.blocking(response.body().close()) *>
            IO.raiseError(
              BackendError.Conflict(
                s"公开页面返回 HTTP ${response.statusCode()}，请手动复制可见内容"
              )
            )
    yield result

  private def followRedirect(
    previousUrl: ResearchSourceUrl,
    response: HttpResponse[java.io.InputStream],
    redirectsRemaining: Int
  ): IO[(ResearchSourceUrl, Array[Byte])] =
    val target = response.headers().firstValue("location").orElse(null)
    Option(target) match
      case None => IO.raiseError(BackendError.Validation("Redirect target is missing"))
      case Some(rawTarget) =>
        val resolved = URI.create(previousUrl.value).resolve(rawTarget).toString
        IO.fromEither(
          ResearchSourceUrl.fromString(resolved)
            .left.map(BackendError.Validation.apply)
            .flatMap { nextUrl =>
              if nextUrl.platform == previousUrl.platform then Right(nextUrl)
              else Left(BackendError.Validation("Cross-platform redirect is not allowed"))
            }
        ).flatMap(fetch(_, redirectsRemaining - 1))

  private def readHtmlResponse(
    sourceUrl: ResearchSourceUrl,
    response: HttpResponse[java.io.InputStream]
  ): IO[(ResearchSourceUrl, Array[Byte])] =
    val contentType = response.headers().firstValue("content-type").orElse("")
    if !contentType.toLowerCase.contains("text/html") &&
        !contentType.toLowerCase.contains("application/xhtml+xml") then
      IO.blocking(response.body().close()) *>
        IO.raiseError(BackendError.Validation("Research source must return HTML"))
    else
      IO.blocking {
        val stream = response.body()
        try
          val bytes = stream.readNBytes(InspectResearchSourceMessage.MaxBodyBytes + 1)
          if bytes.length > InspectResearchSourceMessage.MaxBodyBytes then
            throw BackendError.Validation("Research source HTML exceeds 512 KB")
          sourceUrl -> bytes
        finally stream.close()
      }

  private def ensurePublicAddress(sourceUrl: ResearchSourceUrl): IO[Unit] =
    IO.blocking {
      val host = URI.create(sourceUrl.value).getHost
      val addresses = InetAddress.getAllByName(host).toList
      if addresses.isEmpty || addresses.exists(InspectResearchSourceMessage.isPrivateAddress) then
        throw BackendError.Validation("Research source resolved to a private network address")
    }

object InspectResearchSourceMessage:
  private val MaxBodyBytes = 512 * 1024
  private val client = HttpClient.newBuilder()
    .connectTimeout(Duration.ofSeconds(5))
    .followRedirects(HttpClient.Redirect.NEVER)
    .build()

  private def isPrivateAddress(address: InetAddress): Boolean =
    val bytes = address.getAddress
    val uniqueLocalV6 = bytes.length == 16 && (bytes(0) & 0xfe) == 0xfc
    address.isAnyLocalAddress ||
    address.isLoopbackAddress ||
    address.isLinkLocalAddress ||
    address.isSiteLocalAddress ||
    address.isMulticastAddress ||
    uniqueLocalV6

  given Encoder[InspectResearchSourceMessage] = deriveEncoder[InspectResearchSourceMessage]
  given Decoder[InspectResearchSourceMessage] = deriveDecoder[InspectResearchSourceMessage]
