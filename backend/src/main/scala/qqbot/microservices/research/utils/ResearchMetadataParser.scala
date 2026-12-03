package qqbot.microservices.research.utils

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import qqbot.microservices.research.objects.*

import java.io.ByteArrayInputStream
import scala.util.Try

private[research] object ResearchMetadataParser:
  def parse(
    sourceUrl: ResearchSourceUrl,
    html: Array[Byte]
  ): Either[String, InspectedResearchSource] =
    Try(
      Jsoup.parse(
        ByteArrayInputStream(html),
        null,
        sourceUrl.value
      )
    ).toEither.left.map(_ => "The public page HTML could not be parsed")
      .flatMap(document => buildSource(sourceUrl, document))

  private def buildSource(
    sourceUrl: ResearchSourceUrl,
    document: Document
  ): Either[String, InspectedResearchSource] =
    for
      title <- ResearchTitle.fromString(
        firstContent(document, "meta[property=og:title]")
          .orElse(Option(document.title()).filter(_.trim.nonEmpty))
          .map(_.take(200))
          .getOrElse("")
      )
      description = firstContent(document, "meta[property=og:description]")
        .orElse(firstContent(document, "meta[name=description]"))
        .flatMap(raw => ResearchDescription.fromString(raw.take(2000)).toOption)
      author = firstContent(document, "meta[name=author]")
        .orElse(firstContent(document, "meta[property=article:author]"))
        .orElse(firstText(document, "[itemprop=author] [itemprop=name]"))
        .flatMap(raw => ResearchAuthorName.fromString(raw.take(200)).toOption)
    yield InspectedResearchSource(
      sourceUrl = sourceUrl,
      platform = sourceUrl.platform,
      title = title,
      description = description,
      author = author
    )

  private def firstContent(document: Document, selector: String): Option[String] =
    Option(document.selectFirst(selector))
      .map(_.attr("content").trim)
      .filter(_.nonEmpty)

  private def firstText(document: Document, selector: String): Option[String] =
    Option(document.selectFirst(selector))
      .map(_.text().trim)
      .filter(_.nonEmpty)
