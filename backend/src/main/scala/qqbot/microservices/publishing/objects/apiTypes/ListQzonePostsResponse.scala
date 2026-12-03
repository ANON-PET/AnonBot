package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.QzonePostDraft

final case class ListQzonePostsResponse(
  posts: List[QzonePostDraft],
  connectorConfigured: Boolean
)

object ListQzonePostsResponse:
  given Encoder[ListQzonePostsResponse] = deriveEncoder[ListQzonePostsResponse]
  given Decoder[ListQzonePostsResponse] = deriveDecoder[ListQzonePostsResponse]
