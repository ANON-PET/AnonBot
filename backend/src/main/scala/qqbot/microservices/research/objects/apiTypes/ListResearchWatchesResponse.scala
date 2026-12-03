package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.{ResearchCandidate, ResearchWatch}

final case class ListResearchWatchesResponse(
  watches: List[ResearchWatch],
  candidates: List[ResearchCandidate]
)

object ListResearchWatchesResponse:
  given Encoder[ListResearchWatchesResponse] = deriveEncoder[ListResearchWatchesResponse]
  given Decoder[ListResearchWatchesResponse] = deriveDecoder[ListResearchWatchesResponse]
