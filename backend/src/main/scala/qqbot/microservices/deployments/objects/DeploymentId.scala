package qqbot.microservices.deployments.objects

import io.circe.{Decoder, Encoder}

final case class DeploymentId private (value: Long)

object DeploymentId:
  def fromLong(value: Long): Either[String, DeploymentId] =
    if value > 0 then Right(DeploymentId(value))
    else Left("Deployment ID must be positive")

  given Encoder[DeploymentId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[DeploymentId] = Decoder.decodeLong.emap(fromLong)
