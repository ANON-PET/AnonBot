package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchMentionDraft

final case class ResearchMentionDraftResponse(draft: ResearchMentionDraft)
object ResearchMentionDraftResponse:
  given Encoder[ResearchMentionDraftResponse] = deriveEncoder[ResearchMentionDraftResponse]
  given Decoder[ResearchMentionDraftResponse] = deriveDecoder[ResearchMentionDraftResponse]
