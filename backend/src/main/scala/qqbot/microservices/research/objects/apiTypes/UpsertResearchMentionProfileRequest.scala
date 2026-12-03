package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.{ResearchMentionAccountId, ResearchMentionName, ResearchPlatform}

final case class UpsertResearchMentionProfileRequest(
  platform: ResearchPlatform, accountId: ResearchMentionAccountId,
  displayName: ResearchMentionName
)
object UpsertResearchMentionProfileRequest:
  given Encoder[UpsertResearchMentionProfileRequest] = deriveEncoder[UpsertResearchMentionProfileRequest]
  given Decoder[UpsertResearchMentionProfileRequest] = deriveDecoder[UpsertResearchMentionProfileRequest]
