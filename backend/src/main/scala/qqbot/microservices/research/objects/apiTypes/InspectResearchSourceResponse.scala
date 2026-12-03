package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.InspectedResearchSource

final case class InspectResearchSourceResponse(source: InspectedResearchSource)

object InspectResearchSourceResponse:
  given Encoder[InspectResearchSourceResponse] = deriveEncoder[InspectResearchSourceResponse]
  given Decoder[InspectResearchSourceResponse] = deriveDecoder[InspectResearchSourceResponse]
