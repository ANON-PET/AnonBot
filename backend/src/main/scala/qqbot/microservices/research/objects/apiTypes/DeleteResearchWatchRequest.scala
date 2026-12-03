package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchWatchId

final case class DeleteResearchWatchRequest(watchId: ResearchWatchId)

object DeleteResearchWatchRequest:
  given Encoder[DeleteResearchWatchRequest] = deriveEncoder[DeleteResearchWatchRequest]
  given Decoder[DeleteResearchWatchRequest] = deriveDecoder[DeleteResearchWatchRequest]
