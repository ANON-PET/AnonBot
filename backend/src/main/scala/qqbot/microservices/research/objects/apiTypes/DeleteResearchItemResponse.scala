package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchItemId

final case class DeleteResearchItemResponse(deletedItemId: ResearchItemId)

object DeleteResearchItemResponse:
  given Encoder[DeleteResearchItemResponse] = deriveEncoder[DeleteResearchItemResponse]
  given Decoder[DeleteResearchItemResponse] = deriveDecoder[DeleteResearchItemResponse]
