package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.{ResearchMentionDraft, ResearchMentionProfile}

final case class ListResearchMentionsResponse(
  profiles: List[ResearchMentionProfile], drafts: List[ResearchMentionDraft],
  bilibiliConnectorConfigured: Boolean, heyboxConnectorConfigured: Boolean
)
object ListResearchMentionsResponse:
  given Encoder[ListResearchMentionsResponse] = deriveEncoder[ListResearchMentionsResponse]
  given Decoder[ListResearchMentionsResponse] = deriveDecoder[ListResearchMentionsResponse]
