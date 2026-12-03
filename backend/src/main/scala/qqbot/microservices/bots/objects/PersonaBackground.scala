package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}

final case class PersonaBackground private (value: String)
object PersonaBackground:
  val empty: PersonaBackground = PersonaBackground("")
  def fromString(raw: String): Either[String, PersonaBackground] = PersonaText.normalize(raw, "Persona background", 1000).map(PersonaBackground(_))
  given Encoder[PersonaBackground] = Encoder.encodeString.contramap(_.value)
  given Decoder[PersonaBackground] = Decoder.decodeString.emap(fromString)
