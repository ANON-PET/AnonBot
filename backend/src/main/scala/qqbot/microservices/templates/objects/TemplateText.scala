package qqbot.microservices.templates.objects

private[objects] object TemplateText:
  def validated(raw: String, field: String, maxLength: Int): Either[String, String] =
    val normalized = raw.trim
    if normalized.isEmpty || normalized.length > maxLength then
      Left(s"$field must contain 1 to $maxLength characters")
    else Right(normalized)
