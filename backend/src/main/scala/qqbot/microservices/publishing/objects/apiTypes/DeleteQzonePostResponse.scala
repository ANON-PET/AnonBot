package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.publishing.objects.QzonePostId

final case class DeleteQzonePostResponse(deletedPostId: QzonePostId)

object DeleteQzonePostResponse:
  given Encoder[DeleteQzonePostResponse] = deriveEncoder[DeleteQzonePostResponse]
  given Decoder[DeleteQzonePostResponse] = deriveDecoder[DeleteQzonePostResponse]
