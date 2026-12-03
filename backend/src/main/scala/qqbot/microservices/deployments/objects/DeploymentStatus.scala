package qqbot.microservices.deployments.objects

import io.circe.{Decoder, Encoder}

enum DeploymentStatus:
  case Pending
  case Starting
  case Running
  case Stopped
  case Failed

object DeploymentStatus:
  def toString(status: DeploymentStatus): String =
    status match
      case DeploymentStatus.Pending  => "pending"
      case DeploymentStatus.Starting => "starting"
      case DeploymentStatus.Running  => "running"
      case DeploymentStatus.Stopped  => "stopped"
      case DeploymentStatus.Failed   => "failed"

  def fromString(value: String): Either[String, DeploymentStatus] =
    value.trim.toLowerCase match
      case "pending"  => Right(DeploymentStatus.Pending)
      case "starting" => Right(DeploymentStatus.Starting)
      case "running"  => Right(DeploymentStatus.Running)
      case "stopped"  => Right(DeploymentStatus.Stopped)
      case "failed"   => Right(DeploymentStatus.Failed)
      case other      => Left(s"Unsupported DeploymentStatus value: $other")

  given Encoder[DeploymentStatus] = Encoder.encodeString.contramap(toString)
  given Decoder[DeploymentStatus] = Decoder.decodeString.emap(fromString)
