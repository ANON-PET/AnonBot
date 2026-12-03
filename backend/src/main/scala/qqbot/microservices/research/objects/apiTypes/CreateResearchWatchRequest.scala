package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.{ResearchPlatform, ResearchPreference, ResearchSearchQuery}

final case class CreateResearchWatchRequest(
  platform: ResearchPlatform,
  query: ResearchSearchQuery,
  preference: ResearchPreference
)

object CreateResearchWatchRequest:
  given Encoder[CreateResearchWatchRequest] = deriveEncoder[CreateResearchWatchRequest]
  given Decoder[CreateResearchWatchRequest] = deriveDecoder[CreateResearchWatchRequest]
