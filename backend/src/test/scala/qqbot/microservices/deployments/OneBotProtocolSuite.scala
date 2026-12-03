package qqbot.microservices.deployments

import munit.FunSuite
import qqbot.microservices.conversations.objects.MessageContent
import qqbot.microservices.deployments.objects.onebot.{
  OneBotAction,
  OneBotConversationKind,
  OneBotUserId
}
import qqbot.microservices.deployments.utils.OneBotEventDecoder

final class OneBotProtocolSuite extends FunSuite:
  test("decode a private message event") {
    val result = OneBotEventDecoder.decode(
      """{"post_type":"message","message_type":"private","message_id":-18,"user_id":123456,"raw_message":"你好"}"""
    )

    val event = result.toOption.flatten.getOrElse(fail("Expected a message event"))
    assertEquals(event.kind, OneBotConversationKind.Private)
    assertEquals(event.messageId.value, -18L)
    assertEquals(event.senderId.value, 123456L)
    assertEquals(event.content.value, "你好")
  }

  test("recognize a group message so the private-only handler can ignore it") {
    val result = OneBotEventDecoder.decode(
      """{"post_type":"message","message_type":"group","message_id":19,"user_id":123456,"raw_message":"群消息"}"""
    )

    val event = result.toOption.flatten.getOrElse(fail("Expected a message event"))
    assertEquals(event.kind, OneBotConversationKind.Group)
  }

  test("ignore a non-message OneBot event") {
    val result = OneBotEventDecoder.decode(
      """{"post_type":"meta_event","meta_event_type":"heartbeat"}"""
    )

    assertEquals(result, Right(None))
  }

  test("reject zero as a OneBot message ID") {
    val result = OneBotEventDecoder.decode(
      """{"post_type":"message","message_type":"private","message_id":0,"user_id":123456,"raw_message":"你好"}"""
    )

    assert(result.left.exists(_.contains("message ID must be non-zero")))
  }

  test("encode a private reply as a OneBot v11 action") {
    val recipient = OneBotUserId.fromLong(123456L).toOption.getOrElse(
      fail("Expected a valid OneBot user ID")
    )
    val content = MessageContent.fromString("收到").toOption.getOrElse(
      fail("Expected valid message content")
    )

    val action = OneBotAction.sendPrivateMessage(recipient, content, "request-1")
    val cursor = action.value.hcursor

    assertEquals(cursor.get[String]("action"), Right("send_private_msg"))
    assertEquals(cursor.downField("params").get[Long]("user_id"), Right(123456L))
    assertEquals(cursor.downField("params").get[String]("message"), Right("收到"))
    assertEquals(cursor.get[String]("echo"), Right("request-1"))
  }
