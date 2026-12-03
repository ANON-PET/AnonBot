package qqbot.microservices.deployments.objects

import io.circe.{Decoder, Encoder}

final case class ConnectorAccessToken private[deployments] (value: String)

object ConnectorAccessToken:
  def fromString(raw: String): Either[String, ConnectorAccessToken] =
    val normalized = raw.trim
    if normalized.length < 32 || normalized.length > 200 then
      Left("Connector access token must contain 32 to 200 characters")
    else Right(ConnectorAccessToken(normalized))

  given Encoder[ConnectorAccessToken] =
    Encoder.encodeString.contramap(_.value)
  given Decoder[ConnectorAccessToken] =
    Decoder.decodeString.emap(fromString)
