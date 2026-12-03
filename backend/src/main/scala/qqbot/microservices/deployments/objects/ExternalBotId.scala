package qqbot.microservices.deployments.objects

import io.circe.{Decoder, Encoder}

final case class ExternalBotId private (value: String)

object ExternalBotId:
  def fromString(raw: String): Either[String, ExternalBotId] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 200 then
      Left("External Bot ID must contain 1 to 200 characters")
    else Right(ExternalBotId(normalized))

  given Encoder[ExternalBotId] = Encoder.encodeString.contramap(_.value)
  given Decoder[ExternalBotId] = Decoder.decodeString.emap(fromString)
