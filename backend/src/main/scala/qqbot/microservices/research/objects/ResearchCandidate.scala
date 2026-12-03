package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.shared.model.Timestamp

final case class ResearchCandidate(
  id: ResearchCandidateId,
  watchId: ResearchWatchId,
  source: InspectedResearchSource,
  matchCount: ResearchMatchCount,
  createdAt: Timestamp
)

object ResearchCandidate:
  given Encoder[ResearchCandidate] = deriveEncoder[ResearchCandidate]
  given Decoder[ResearchCandidate] = deriveDecoder[ResearchCandidate]
