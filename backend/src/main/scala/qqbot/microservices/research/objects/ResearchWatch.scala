package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.shared.model.Timestamp

final case class ResearchWatch(
  id: ResearchWatchId,
  ownerId: UserId,
  platform: ResearchPlatform,
  query: ResearchSearchQuery,
  preference: ResearchPreference,
  lastAttemptAt: Option[Timestamp],
  lastCheckedAt: Option[Timestamp],
  lastError: Option[String],
  createdAt: Timestamp
)

object ResearchWatch:
  given Encoder[ResearchWatch] = deriveEncoder[ResearchWatch]
  given Decoder[ResearchWatch] = deriveDecoder[ResearchWatch]
