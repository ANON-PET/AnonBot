package qqbot.microservices.deployments.utils

import io.circe.Json
import io.circe.parser.parse
import qqbot.microservices.conversations.objects.MessageContent
import qqbot.microservices.deployments.objects.onebot.{
  OneBotConversationKind,
  OneBotMessageEvent,
  OneBotMessageId,
  OneBotUserId
}

private[deployments] object OneBotEventDecoder:
  def decode(raw: String): Either[String, Option[OneBotMessageEvent]] =
    parse(raw).left.map(_.message).flatMap(decodeJson)

  private def decodeJson(json: Json): Either[String, Option[OneBotMessageEvent]] =
    val cursor = json.hcursor
    cursor.get[String]("post_type") match
      case Right("message") =>
        for
          kind <- cursor.get[String]("message_type").left.map(_.message).map {
            case "private" => Some(OneBotConversationKind.Private)
            case "group"   => Some(OneBotConversationKind.Group)
            case _         => None
          }
          result <- kind match
            case Some(value) => decodeMessage(cursor, value).map(Some(_))
            case None        => Right(None)
        yield result
      case Right(_) => Right(None)
      case Left(_)  => Right(None)

  private def decodeMessage(
    cursor: io.circe.HCursor,
    kind: OneBotConversationKind
  ): Either[String, OneBotMessageEvent] =
    for
      rawMessageId <- cursor.get[Long]("message_id").left.map(_.message)
      messageId <- OneBotMessageId.fromLong(rawMessageId)
      rawSenderId <- cursor.get[Long]("user_id").left.map(_.message)
      senderId <- OneBotUserId.fromLong(rawSenderId)
      rawContent <- cursor.get[String]("raw_message").left.map(_.message)
      content <- MessageContent.fromString(rawContent)
    yield OneBotMessageEvent(kind, messageId, senderId, content)
