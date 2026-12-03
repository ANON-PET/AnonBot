package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}

final case class GroupRoleDescription private (value: String)
object GroupRoleDescription:
  val empty: GroupRoleDescription = GroupRoleDescription("")
  def fromString(raw: String): Either[String, GroupRoleDescription] = PersonaText.normalize(raw, "Group role", 1000).map(GroupRoleDescription(_))
  given Encoder[GroupRoleDescription] = Encoder.encodeString.contramap(_.value)
  given Decoder[GroupRoleDescription] = Decoder.decodeString.emap(fromString)
