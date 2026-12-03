package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchItem

final case class ListResearchItemsResponse(items: List[ResearchItem])

object ListResearchItemsResponse:
  given Encoder[ListResearchItemsResponse] = deriveEncoder[ListResearchItemsResponse]
  given Decoder[ListResearchItemsResponse] = deriveDecoder[ListResearchItemsResponse]
