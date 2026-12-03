package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.{ResearchMentionDraftId, ResearchMentionText}

final case class UpdateResearchMentionDraftRequest(draftId: ResearchMentionDraftId, text: ResearchMentionText)
object UpdateResearchMentionDraftRequest:
  given Encoder[UpdateResearchMentionDraftRequest] = deriveEncoder[UpdateResearchMentionDraftRequest]
  given Decoder[UpdateResearchMentionDraftRequest] = deriveDecoder[UpdateResearchMentionDraftRequest]
