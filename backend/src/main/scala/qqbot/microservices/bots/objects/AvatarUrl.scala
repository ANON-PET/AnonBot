package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}

import java.net.URI
import scala.util.Try

final case class AvatarUrl private (value: String)

object AvatarUrl:
  def fromString(raw: String): Either[String, AvatarUrl] =
    val normalized = raw.trim
    if normalized.isEmpty then Left("Avatar URL cannot be empty")
    else
      Try(URI.create(normalized)).toEither
        .left.map(_ => "Avatar URL is invalid")
        .flatMap { uri =>
          if uri.getScheme == "http" || uri.getScheme == "https" then
            Right(AvatarUrl(normalized))
          else Left("Avatar URL must use http or https")
        }

  given Encoder[AvatarUrl] = Encoder.encodeString.contramap(_.value)
  given Decoder[AvatarUrl] = Decoder.decodeString.emap(fromString)
