package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchMentionProfile

final case class ResearchMentionProfileResponse(profile: ResearchMentionProfile)
object ResearchMentionProfileResponse:
  given Encoder[ResearchMentionProfileResponse] = deriveEncoder[ResearchMentionProfileResponse]
  given Decoder[ResearchMentionProfileResponse] = deriveDecoder[ResearchMentionProfileResponse]
