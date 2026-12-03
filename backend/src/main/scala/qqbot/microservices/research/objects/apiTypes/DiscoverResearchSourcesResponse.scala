package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.DiscoveredResearchSource

final case class DiscoverResearchSourcesResponse(
  sources: List[DiscoveredResearchSource]
)

object DiscoverResearchSourcesResponse:
  given Encoder[DiscoverResearchSourcesResponse] = deriveEncoder[DiscoverResearchSourcesResponse]
  given Decoder[DiscoverResearchSourcesResponse] = deriveDecoder[DiscoverResearchSourcesResponse]
