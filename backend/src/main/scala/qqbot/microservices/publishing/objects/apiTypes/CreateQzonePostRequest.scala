package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.{QzonePostContent, QzoneVisibility}
import qqbot.shared.model.Timestamp

final case class CreateQzonePostRequest(
  content: QzonePostContent,
  visibility: QzoneVisibility,
  scheduledAt: Timestamp
)

object CreateQzonePostRequest:
  given Encoder[CreateQzonePostRequest] = deriveEncoder[CreateQzonePostRequest]
  given Decoder[CreateQzonePostRequest] = deriveDecoder[CreateQzonePostRequest]
