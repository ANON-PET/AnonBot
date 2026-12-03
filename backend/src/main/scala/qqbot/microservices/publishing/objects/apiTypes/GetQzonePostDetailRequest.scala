package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.publishing.objects.QzoneRemotePostId

final case class GetQzonePostDetailRequest(targetUin: OneBotUserId, postId: QzoneRemotePostId)
object GetQzonePostDetailRequest:
  given Encoder[GetQzonePostDetailRequest] = deriveEncoder[GetQzonePostDetailRequest]
  given Decoder[GetQzonePostDetailRequest] = deriveDecoder[GetQzonePostDetailRequest]
