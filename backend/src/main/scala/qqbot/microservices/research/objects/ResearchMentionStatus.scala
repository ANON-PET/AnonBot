package qqbot.microservices.research.objects

import io.circe.{Decoder, Encoder}

enum ResearchMentionStatus:
  case Draft, Approved, Sending, Published, Failed
object ResearchMentionStatus:
  def toString(value: ResearchMentionStatus): String = value match
    case ResearchMentionStatus.Draft => "draft"
    case ResearchMentionStatus.Approved => "approved"
    case ResearchMentionStatus.Sending => "sending"
    case ResearchMentionStatus.Published => "published"
    case ResearchMentionStatus.Failed => "failed"
  def fromString(raw: String): Either[String, ResearchMentionStatus] = raw match
    case "draft" => Right(ResearchMentionStatus.Draft)
    case "approved" => Right(ResearchMentionStatus.Approved)
    case "sending" => Right(ResearchMentionStatus.Sending)
    case "published" => Right(ResearchMentionStatus.Published)
    case "failed" => Right(ResearchMentionStatus.Failed)
    case _ => Left("Unknown mention draft status")
  given Encoder[ResearchMentionStatus] = Encoder.encodeString.contramap(toString)
  given Decoder[ResearchMentionStatus] = Decoder.decodeString.emap(fromString)
