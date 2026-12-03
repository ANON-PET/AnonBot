package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.publishing.objects.{QzoneRemoteCommentSummary, QzoneRemotePostSummary}

final case class GetQzonePostDetailResponse(
  targetUin: OneBotUserId, post: QzoneRemotePostSummary,
  comments: List[QzoneRemoteCommentSummary]
)
object GetQzonePostDetailResponse:
  given Encoder[GetQzonePostDetailResponse] = deriveEncoder[GetQzonePostDetailResponse]
  given Decoder[GetQzonePostDetailResponse] = deriveDecoder[GetQzonePostDetailResponse]
