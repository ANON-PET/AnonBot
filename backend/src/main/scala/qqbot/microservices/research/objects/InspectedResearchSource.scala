package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}

final case class InspectedResearchSource(
  sourceUrl: ResearchSourceUrl,
  platform: ResearchPlatform,
  title: ResearchTitle,
  description: Option[ResearchDescription],
  author: Option[ResearchAuthorName]
)

object InspectedResearchSource:
  given Encoder[InspectedResearchSource] = deriveEncoder[InspectedResearchSource]
  given Decoder[InspectedResearchSource] = deriveDecoder[InspectedResearchSource]
