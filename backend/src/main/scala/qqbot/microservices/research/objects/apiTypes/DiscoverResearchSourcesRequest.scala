package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.{ResearchPlatform, ResearchPreference, ResearchSearchQuery}

final case class DiscoverResearchSourcesRequest(
  platform: ResearchPlatform,
  query: ResearchSearchQuery,
  preference: ResearchPreference
)

object DiscoverResearchSourcesRequest:
  given Encoder[DiscoverResearchSourcesRequest] = deriveEncoder[DiscoverResearchSourcesRequest]
  given Decoder[DiscoverResearchSourcesRequest] = deriveDecoder[DiscoverResearchSourcesRequest]
