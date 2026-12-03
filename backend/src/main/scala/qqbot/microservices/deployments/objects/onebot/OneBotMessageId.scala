package qqbot.microservices.deployments.objects.onebot

final case class OneBotMessageId private (value: Long)

object OneBotMessageId:
  def fromLong(value: Long): Either[String, OneBotMessageId] =
    if value == 0 then Left("OneBot message ID must be non-zero")
    else Right(OneBotMessageId(value))
