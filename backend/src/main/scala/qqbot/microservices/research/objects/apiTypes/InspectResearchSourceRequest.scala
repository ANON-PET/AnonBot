package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchSourceUrl

final case class InspectResearchSourceRequest(sourceUrl: ResearchSourceUrl)

object InspectResearchSourceRequest:
  given Encoder[InspectResearchSourceRequest] = deriveEncoder[InspectResearchSourceRequest]
  given Decoder[InspectResearchSourceRequest] = deriveDecoder[InspectResearchSourceRequest]
