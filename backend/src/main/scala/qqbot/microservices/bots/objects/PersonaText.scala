package qqbot.microservices.bots.objects

private[objects] object PersonaText:
  def normalize(raw: String, fieldName: String, maxLength: Int): Either[String, String] =
    val normalized = raw.trim
    if normalized.length > maxLength then
      Left(s"$fieldName must not exceed $maxLength characters")
    else Right(normalized)
