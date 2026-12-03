package qqbot.microservices.skills.objects

import io.circe.{Decoder, Encoder}

final case class SkillInstructions private (value: String)
object SkillInstructions:
  def fromString(raw: String): Either[String, SkillInstructions] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 4000 then Left("Skill instructions must contain 1 to 4000 characters")
    else Right(SkillInstructions(normalized))
  given Encoder[SkillInstructions] = Encoder.encodeString.contramap(_.value)
  given Decoder[SkillInstructions] = Decoder.decodeString.emap(fromString)
