package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId

final case class QzoneAccountResponse(targetUin: OneBotUserId)
object QzoneAccountResponse:
  given Encoder[QzoneAccountResponse] = deriveEncoder[QzoneAccountResponse]
  given Decoder[QzoneAccountResponse] = deriveDecoder[QzoneAccountResponse]
