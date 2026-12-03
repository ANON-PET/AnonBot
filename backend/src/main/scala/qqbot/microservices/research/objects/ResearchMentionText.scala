package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

final case class ResearchMentionText private (value: String)
object ResearchMentionText:
  def suggest(profile: ResearchMentionProfile, source: InspectedResearchSource): ResearchMentionText =
    ResearchMentionText(s"@${profile.displayName.value} 这条内容与你关注的主题有关：${source.title.value}")

  def fromString(raw: String): Either[String, ResearchMentionText] =
    val value = raw.trim
    if value.nonEmpty && value.length <= 500 then Right(ResearchMentionText(value))
    else Left("Mention comment must contain 1 to 500 characters")
  given Encoder[ResearchMentionText] = Encoder.encodeString.contramap(_.value)
  given Decoder[ResearchMentionText] = Decoder.decodeString.emap(fromString)
