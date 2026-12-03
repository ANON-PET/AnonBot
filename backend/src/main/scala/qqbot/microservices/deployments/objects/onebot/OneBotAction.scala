package qqbot.microservices.deployments.objects.onebot

import io.circe.Json
import qqbot.microservices.conversations.objects.MessageContent

final case class OneBotAction(value: Json)

object OneBotAction:
  def sendPrivateMessage(
    recipientId: OneBotUserId,
    content: MessageContent,
    echo: String
  ): OneBotAction =
    OneBotAction(
      Json.obj(
        "action" -> Json.fromString("send_private_msg"),
        "params" -> Json.obj(
          "user_id" -> Json.fromLong(recipientId.value),
          "message" -> Json.fromString(content.value)
        ),
        "echo" -> Json.fromString(echo)
      )
    )
