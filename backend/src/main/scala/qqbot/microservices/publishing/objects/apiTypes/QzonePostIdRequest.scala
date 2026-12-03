package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.QzonePostId

final case class QzonePostIdRequest(postId: QzonePostId)

object QzonePostIdRequest:
  given Encoder[QzonePostIdRequest] = deriveEncoder[QzonePostIdRequest]
  given Decoder[QzonePostIdRequest] = deriveDecoder[QzonePostIdRequest]
