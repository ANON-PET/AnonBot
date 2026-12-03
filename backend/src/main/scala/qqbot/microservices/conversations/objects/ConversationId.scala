package qqbot.microservices.conversations.objects

import io.circe.{Decoder, Encoder}

final case class ConversationId private (value: Long)

object ConversationId:
  def fromLong(value: Long): Either[String, ConversationId] =
    if value > 0 then Right(ConversationId(value))
    else Left("Conversation ID must be positive")

  given Encoder[ConversationId] = Encoder.encodeLong.contramap(_.value)
  given Decoder[ConversationId] = Decoder.decodeLong.emap(fromLong)
