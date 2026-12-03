package qqbot.microservices.accounts.objects

import io.circe.{Decoder, Encoder}

enum UserRole:
  case Creator
  case Admin

object UserRole:
  def toString(role: UserRole): String =
    role match
      case UserRole.Creator => "creator"
      case UserRole.Admin   => "admin"

  def fromString(value: String): Either[String, UserRole] =
    value.trim.toLowerCase match
      case "creator" => Right(UserRole.Creator)
      case "admin"   => Right(UserRole.Admin)
      case other     => Left(s"Unsupported UserRole value: $other")

  given Encoder[UserRole] = Encoder.encodeString.contramap(toString)
  given Decoder[UserRole] = Decoder.decodeString.emap(fromString)
