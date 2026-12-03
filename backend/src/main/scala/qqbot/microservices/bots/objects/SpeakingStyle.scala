package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}

final case class SpeakingStyle private (value: String)
object SpeakingStyle:
  val empty: SpeakingStyle = SpeakingStyle("")
  def fromString(raw: String): Either[String, SpeakingStyle] = PersonaText.normalize(raw, "Speaking style", 1000).map(SpeakingStyle(_))
  given Encoder[SpeakingStyle] = Encoder.encodeString.contramap(_.value)
  given Decoder[SpeakingStyle] = Decoder.decodeString.emap(fromString)
