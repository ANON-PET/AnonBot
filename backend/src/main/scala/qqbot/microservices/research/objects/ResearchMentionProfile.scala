package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId

final case class ResearchMentionProfile(
  id: ResearchMentionProfileId, ownerId: UserId, platform: ResearchPlatform,
  accountId: ResearchMentionAccountId, displayName: ResearchMentionName
)
object ResearchMentionProfile:
  given Encoder[ResearchMentionProfile] = deriveEncoder[ResearchMentionProfile]
  given Decoder[ResearchMentionProfile] = deriveDecoder[ResearchMentionProfile]
