package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.publishing.objects.QzoneRemotePostSummary

final case class ListQzoneTargetPostsResponse(targetUin: OneBotUserId, posts: List[QzoneRemotePostSummary])
object ListQzoneTargetPostsResponse:
  given Encoder[ListQzoneTargetPostsResponse] = deriveEncoder[ListQzoneTargetPostsResponse]
  given Decoder[ListQzoneTargetPostsResponse] = deriveDecoder[ListQzoneTargetPostsResponse]
