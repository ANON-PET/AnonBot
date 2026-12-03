package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class GenerationAttemptCount private (value: Int)

object GenerationAttemptCount:
  val zero: GenerationAttemptCount = GenerationAttemptCount(0)
  val maximum: GenerationAttemptCount = GenerationAttemptCount(3)

  def fromInt(value: Int): Either[String, GenerationAttemptCount] =
    if value >= 0 then Right(GenerationAttemptCount(value))
    else Left("Generation attempt count cannot be negative")

  given Encoder[GenerationAttemptCount] = Encoder.encodeInt.contramap(_.value)
  given Decoder[GenerationAttemptCount] = Decoder.decodeInt.emap(fromInt)
