package qqbot.microservices.accounts.objects

final case class ProtectedModelKey private (value: String):
  override def toString: String = "ProtectedModelKey([redacted])"

object ProtectedModelKey:
  def fromString(raw: String): Either[String, ProtectedModelKey] =
    if raw.nonEmpty && raw.length <= 2000 then Right(ProtectedModelKey(raw))
    else Left("Protected model key has an invalid length")
