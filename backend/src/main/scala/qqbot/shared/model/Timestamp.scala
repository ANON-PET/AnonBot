package qqbot.shared.model

import io.circe.{Decoder, Encoder}

import java.time.Instant
import scala.util.Try

final case class Timestamp private (value: Instant)

object Timestamp:
  def fromInstant(value: Instant): Timestamp = Timestamp(value)

  def fromString(raw: String): Either[String, Timestamp] =
    Try(Instant.parse(raw.trim)).toEither
      .left
      .map(_ => "Timestamp must use ISO-8601 instant format")
      .map(Timestamp.apply)

  given Encoder[Timestamp] =
    Encoder.encodeString.contramap(_.value.toString)
  given Decoder[Timestamp] = Decoder.decodeString.emap(fromString)
