package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}

final case class SystemPrompt private (value: String)
object SystemPrompt:
  val empty: SystemPrompt = SystemPrompt("")
  def fromString(raw: String): Either[String, SystemPrompt] = PersonaText.normalize(raw, "System prompt", 4000).map(SystemPrompt(_))
  given Encoder[SystemPrompt] = Encoder.encodeString.contramap(_.value)
  given Decoder[SystemPrompt] = Decoder.decodeString.emap(fromString)
