package qqbot.microservices.deployments.objects.onebot

import io.circe.{Decoder, Encoder}

final case class OneBotUserId private (value: Long)

object OneBotUserId:
  def fromLong(value: Long): Either[String, OneBotUserId] =
    if value > 0 then Right(OneBotUserId(value))
    else Left("OneBot user ID must be positive")

  given Encoder[OneBotUserId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[OneBotUserId] = Decoder.decodeLong.emap(fromLong)
