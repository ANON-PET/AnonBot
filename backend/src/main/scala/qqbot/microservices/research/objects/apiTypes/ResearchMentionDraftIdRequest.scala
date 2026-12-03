package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchMentionDraftId

final case class ResearchMentionDraftIdRequest(draftId: ResearchMentionDraftId)
object ResearchMentionDraftIdRequest:
  given Encoder[ResearchMentionDraftIdRequest] = deriveEncoder[ResearchMentionDraftIdRequest]
  given Decoder[ResearchMentionDraftIdRequest] = deriveDecoder[ResearchMentionDraftIdRequest]
