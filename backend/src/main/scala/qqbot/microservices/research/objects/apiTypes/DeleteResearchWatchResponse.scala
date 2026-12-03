package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchWatchId

final case class DeleteResearchWatchResponse(deletedWatchId: ResearchWatchId)

object DeleteResearchWatchResponse:
  given Encoder[DeleteResearchWatchResponse] = deriveEncoder[DeleteResearchWatchResponse]
  given Decoder[DeleteResearchWatchResponse] = deriveDecoder[DeleteResearchWatchResponse]
