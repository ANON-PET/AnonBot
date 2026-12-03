package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchPlatform

final case class ResearchMentionPlatformRequest(platform: ResearchPlatform)
object ResearchMentionPlatformRequest:
  given Encoder[ResearchMentionPlatformRequest] = deriveEncoder[ResearchMentionPlatformRequest]
  given Decoder[ResearchMentionPlatformRequest] = deriveDecoder[ResearchMentionPlatformRequest]
