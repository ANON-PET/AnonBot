package qqbot.microservices.publishing.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}

final case class QzoneRemotePostSummary(postId: QzoneRemotePostId, content: String, commentCount: Int)
object QzoneRemotePostSummary:
  given Encoder[QzoneRemotePostSummary] = deriveEncoder[QzoneRemotePostSummary]
  given Decoder[QzoneRemotePostSummary] = deriveDecoder[QzoneRemotePostSummary]
