package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.accounts.objects.UserId
import qqbot.shared.model.Timestamp

final case class ResearchMentionDraft(
  id: ResearchMentionDraftId, ownerId: UserId,
  platform: ResearchPlatform, sourceUrl: ResearchSourceUrl,
  title: ResearchTitle, accountId: ResearchMentionAccountId,
  displayName: ResearchMentionName, text: ResearchMentionText,
  status: ResearchMentionStatus, remoteCommentId: Option[ResearchRemoteCommentId],
  failureReason: Option[String], createdAt: Timestamp
)
object ResearchMentionDraft:
  given Encoder[ResearchMentionDraft] = deriveEncoder[ResearchMentionDraft]
  given Decoder[ResearchMentionDraft] = deriveDecoder[ResearchMentionDraft]
