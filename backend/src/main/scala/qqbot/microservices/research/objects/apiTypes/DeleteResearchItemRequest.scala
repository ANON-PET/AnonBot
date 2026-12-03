package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchItemId

final case class DeleteResearchItemRequest(itemId: ResearchItemId)

object DeleteResearchItemRequest:
  given Encoder[DeleteResearchItemRequest] = deriveEncoder[DeleteResearchItemRequest]
  given Decoder[DeleteResearchItemRequest] = deriveDecoder[DeleteResearchItemRequest]
