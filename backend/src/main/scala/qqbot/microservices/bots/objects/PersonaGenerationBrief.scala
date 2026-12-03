package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}

final case class PersonaGenerationBrief private (value: String)

object PersonaGenerationBrief:
  def fromString(raw: String): Either[String, PersonaGenerationBrief] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 2000 then
      Left("Persona generation brief must contain 1 to 2000 characters")
    else Right(PersonaGenerationBrief(normalized))

  given Encoder[PersonaGenerationBrief] = Encoder.encodeString.contramap(_.value)
  given Decoder[PersonaGenerationBrief] = Decoder.decodeString.emap(fromString)
