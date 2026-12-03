package qqbot.microservices.accounts.objects

import io.circe.{Decoder, Encoder}

enum ModelKeyPurpose:
  case Chat, Assistant

object ModelKeyPurpose:
  def fromString(raw: String): Either[String, ModelKeyPurpose] = raw match
    case "chat" => Right(ModelKeyPurpose.Chat)
    case "assistant" => Right(ModelKeyPurpose.Assistant)
    case _ => Left("Model key purpose must be chat or assistant")

  def toString(value: ModelKeyPurpose): String = value match
    case ModelKeyPurpose.Chat => "chat"
    case ModelKeyPurpose.Assistant => "assistant"

  given Encoder[ModelKeyPurpose] = Encoder.encodeString.contramap(toString)
  given Decoder[ModelKeyPurpose] = Decoder.decodeString.emap(fromString)
