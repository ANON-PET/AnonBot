package qqbot.microservices.skills.objects

import io.circe.{Decoder, Encoder}

final case class BotSkillId private (value: Long)

object BotSkillId:
  def fromLong(value: Long): Either[String, BotSkillId] =
    if value > 0 then Right(BotSkillId(value))
    else Left("Bot skill ID must be positive")

  given Encoder[BotSkillId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[BotSkillId] = Decoder.decodeLong.emap(fromLong)
