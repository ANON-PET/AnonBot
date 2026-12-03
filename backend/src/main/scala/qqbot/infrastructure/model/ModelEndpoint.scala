package qqbot.infrastructure.model

import java.net.URI
import scala.util.Try

final case class ModelEndpoint private (value: URI)

object ModelEndpoint:
  def fromString(raw: String): Either[String, ModelEndpoint] =
    Try(URI.create(raw.trim))
      .toEither
      .left
      .map(_ => "Model endpoint is not a valid URI")
      .flatMap { uri =>
        Option(uri.getScheme).map(_.toLowerCase) match
          case Some("http") | Some("https") => Right(ModelEndpoint(uri))
          case _ => Left("Model endpoint must use http or https")
      }
