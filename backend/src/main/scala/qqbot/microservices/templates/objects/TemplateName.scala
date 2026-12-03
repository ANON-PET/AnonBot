package qqbot.microservices.templates.objects

import io.circe.{Decoder, Encoder}

final case class TemplateName private (value: String)
object TemplateName:
  def fromString(raw: String): Either[String, TemplateName] = TemplateText.validated(raw, "Template name", 80).map(TemplateName(_))
  given Encoder[TemplateName] = Encoder.encodeString.contramap(_.value)
  given Decoder[TemplateName] = Decoder.decodeString.emap(fromString)
