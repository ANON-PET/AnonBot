package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.publishing.objects.QzoneCommentDraft

final case class ListQzoneCommentsResponse(
  allowedAccounts: List[OneBotUserId], comments: List[QzoneCommentDraft],
  publisherAccount: Option[OneBotUserId]
)
object ListQzoneCommentsResponse:
  given Encoder[ListQzoneCommentsResponse] = deriveEncoder[ListQzoneCommentsResponse]
  given Decoder[ListQzoneCommentsResponse] = deriveDecoder[ListQzoneCommentsResponse]
