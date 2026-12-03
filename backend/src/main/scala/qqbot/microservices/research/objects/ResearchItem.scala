package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.shared.model.Timestamp

final case class ResearchItem(
  id: ResearchItemId,
  ownerId: UserId,
  platform: ResearchPlatform,
  sourceUrl: ResearchSourceUrl,
  title: ResearchTitle,
  summary: ResearchSummary,
  createdAt: Timestamp
)

object ResearchItem:
  given Encoder[ResearchItem] = deriveEncoder[ResearchItem]
  given Decoder[ResearchItem] = deriveDecoder[ResearchItem]
