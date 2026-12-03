package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId

final case class QzoneAccountRequest(targetUin: OneBotUserId)
object QzoneAccountRequest:
  given Encoder[QzoneAccountRequest] = deriveEncoder[QzoneAccountRequest]
  given Decoder[QzoneAccountRequest] = deriveDecoder[QzoneAccountRequest]
