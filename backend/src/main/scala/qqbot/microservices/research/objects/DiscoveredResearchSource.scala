package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}

final case class DiscoveredResearchSource(
  source: InspectedResearchSource,
  matchedTerms: List[String]
)

object DiscoveredResearchSource:
  given Encoder[DiscoveredResearchSource] = deriveEncoder[DiscoveredResearchSource]
  given Decoder[DiscoveredResearchSource] = deriveDecoder[DiscoveredResearchSource]
