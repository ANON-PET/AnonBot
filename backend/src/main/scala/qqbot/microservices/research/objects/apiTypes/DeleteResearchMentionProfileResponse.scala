package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchPlatform

final case class DeleteResearchMentionProfileResponse(deletedPlatform: ResearchPlatform)
object DeleteResearchMentionProfileResponse:
  given Encoder[DeleteResearchMentionProfileResponse] = deriveEncoder[DeleteResearchMentionProfileResponse]
  given Decoder[DeleteResearchMentionProfileResponse] = deriveDecoder[DeleteResearchMentionProfileResponse]
