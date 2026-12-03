package qqbot.infrastructure.routing

object APIName:
  def fromMessageClass(messageClass: Class[?]): String =
    messageClass.getSimpleName.stripSuffix("Message").toLowerCase
