package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

import java.util.UUID
import scala.util.Try

final case class ClientRequestId private (value: UUID)

object ClientRequestId:
  def fromUUID(value: UUID): ClientRequestId = ClientRequestId(value)

  def fromString(raw: String): Either[String, ClientRequestId] =
    Try(UUID.fromString(raw.trim))
      .toEither
      .left
      .map(_ => "Client request ID must be a UUID")
      .map(ClientRequestId(_))

  given Encoder[ClientRequestId] =
    Encoder.encodeString.contramap(_.value.toString)
  given Decoder[ClientRequestId] = Decoder.decodeString.emap(fromString)
