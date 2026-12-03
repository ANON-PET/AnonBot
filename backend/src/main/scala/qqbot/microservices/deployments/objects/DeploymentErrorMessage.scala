package qqbot.microservices.deployments.objects

import io.circe.{Decoder, Encoder}

final case class DeploymentErrorMessage private (value: String)

object DeploymentErrorMessage:
  val eventProcessingFailed: DeploymentErrorMessage =
    DeploymentErrorMessage("连接器事件处理失败，请查看后端日志")

  def fromString(raw: String): Either[String, DeploymentErrorMessage] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 2000 then
      Left("Deployment error message must contain 1 to 2000 characters")
    else Right(DeploymentErrorMessage(normalized))

  given Encoder[DeploymentErrorMessage] = Encoder.encodeString.contramap(_.value)
  given Decoder[DeploymentErrorMessage] = Decoder.decodeString.emap(fromString)
