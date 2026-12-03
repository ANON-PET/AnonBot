package qqbot.microservices.templates.objects

import io.circe.{Decoder, Encoder}

final case class TemplateDescription private (value: String)
object TemplateDescription:
  def fromString(raw: String): Either[String, TemplateDescription] = TemplateText.validated(raw, "Template description", 1000).map(TemplateDescription(_))
  given Encoder[TemplateDescription] = Encoder.encodeString.contramap(_.value)
  given Decoder[TemplateDescription] = Decoder.decodeString.emap(fromString)
