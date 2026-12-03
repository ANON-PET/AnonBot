package qqbot.microservices.skills.objects

import io.circe.{Decoder, Encoder}

enum SkillType:
  case QuestionAnswer
  case Reminder
  case Poll
  case GroupGame
  case DailySummary

object SkillType:
  def toString(skillType: SkillType): String =
    skillType match
      case SkillType.QuestionAnswer => "question_answer"
      case SkillType.Reminder       => "reminder"
      case SkillType.Poll           => "poll"
      case SkillType.GroupGame      => "group_game"
      case SkillType.DailySummary   => "daily_summary"

  def fromString(value: String): Either[String, SkillType] =
    value.trim.toLowerCase match
      case "question_answer" => Right(SkillType.QuestionAnswer)
      case "reminder"        => Right(SkillType.Reminder)
      case "poll"            => Right(SkillType.Poll)
      case "group_game"      => Right(SkillType.GroupGame)
      case "daily_summary"   => Right(SkillType.DailySummary)
      case other             => Left(s"Unsupported SkillType value: $other")

  given Encoder[SkillType] = Encoder.encodeString.contramap(toString)
  given Decoder[SkillType] = Decoder.decodeString.emap(fromString)
