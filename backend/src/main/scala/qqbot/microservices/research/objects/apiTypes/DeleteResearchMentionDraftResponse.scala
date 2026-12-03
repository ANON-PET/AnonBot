package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchMentionDraftId

final case class DeleteResearchMentionDraftResponse(deletedDraftId: ResearchMentionDraftId)
object DeleteResearchMentionDraftResponse:
  given Encoder[DeleteResearchMentionDraftResponse] = deriveEncoder[DeleteResearchMentionDraftResponse]
  given Decoder[DeleteResearchMentionDraftResponse] = deriveDecoder[DeleteResearchMentionDraftResponse]
