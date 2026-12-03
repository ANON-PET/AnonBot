package qqbot.microservices.deployments.objects

import io.circe.{Decoder, Encoder}

import java.net.URI
import scala.util.Try

final case class ConnectorWebSocketUrl private (value: String)

object ConnectorWebSocketUrl:
  val localDefault: ConnectorWebSocketUrl =
    ConnectorWebSocketUrl("ws://127.0.0.1:8080/connectors/onebot/v11/ws")

  def fromString(raw: String): Either[String, ConnectorWebSocketUrl] =
    val normalized = raw.trim
    Try(URI.create(normalized)).toEither
      .left.map(_ => "Connector WebSocket URL is invalid")
      .flatMap { uri =>
        Option(uri.getScheme).map(_.toLowerCase) match
          case Some("ws") | Some("wss") => Right(ConnectorWebSocketUrl(normalized))
          case _ => Left("Connector WebSocket URL must use ws or wss")
      }

  given Encoder[ConnectorWebSocketUrl] =
    Encoder.encodeString.contramap(_.value)
  given Decoder[ConnectorWebSocketUrl] =
    Decoder.decodeString.emap(fromString)
