package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class ConversationTitle private (value: String)
object ConversationTitle:
  def fromString(raw: String): Either[String, ConversationTitle] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > 120 then Left("Conversation title must contain 1 to 120 characters")
    else Right(ConversationTitle(normalized))
  given Encoder[ConversationTitle] = Encoder.encodeString.contramap(_.value)
  given Decoder[ConversationTitle] = Decoder.decodeString.emap(fromString)
