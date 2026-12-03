package qqbot.microservices.skills.objects

import io.circe.{Decoder, Encoder}

final case class SkillName private (value: String)
object SkillName:
  def fromString(raw: String): Either[String, SkillName] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 80 then Left("Skill name must contain 1 to 80 characters")
    else Right(SkillName(normalized))
  given Encoder[SkillName] = Encoder.encodeString.contramap(_.value)
  given Decoder[SkillName] = Decoder.decodeString.emap(fromString)
