package qqbot.microservices.templates.objects

import io.circe.{Decoder, Encoder}
import qqbot.microservices.bots.objects.AvatarUrl

final case class PreviewImageUrl private (value: String)
object PreviewImageUrl:
  def fromString(raw: String): Either[String, PreviewImageUrl] = AvatarUrl.fromString(raw).map(value => PreviewImageUrl(value.value))
  given Encoder[PreviewImageUrl] = Encoder.encodeString.contramap(_.value)
  given Decoder[PreviewImageUrl] = Decoder.decodeString.emap(fromString)
