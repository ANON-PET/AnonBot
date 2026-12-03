package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}

final case class PersonalityDescription private (value: String)
object PersonalityDescription:
  val empty: PersonalityDescription = PersonalityDescription("")
  def fromString(raw: String): Either[String, PersonalityDescription] = PersonaText.normalize(raw, "Personality", 1000).map(PersonalityDescription(_))
  given Encoder[PersonalityDescription] = Encoder.encodeString.contramap(_.value)
  given Decoder[PersonalityDescription] = Decoder.decodeString.emap(fromString)
