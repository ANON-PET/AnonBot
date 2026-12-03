package qqbot.microservices.deployments.objects.onebot

import qqbot.microservices.conversations.objects.MessageContent

enum OneBotConversationKind:
  case Private
  case Group

final case class OneBotMessageEvent(
  kind: OneBotConversationKind,
  messageId: OneBotMessageId,
  senderId: OneBotUserId,
  content: MessageContent
)
