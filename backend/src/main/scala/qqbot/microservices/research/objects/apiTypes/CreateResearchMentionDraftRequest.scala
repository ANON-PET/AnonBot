package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.{ResearchCandidateId, ResearchMentionText}

final case class CreateResearchMentionDraftRequest(candidateId: ResearchCandidateId, text: ResearchMentionText)
object CreateResearchMentionDraftRequest:
  given Encoder[CreateResearchMentionDraftRequest] = deriveEncoder[CreateResearchMentionDraftRequest]
  given Decoder[CreateResearchMentionDraftRequest] = deriveDecoder[CreateResearchMentionDraftRequest]
