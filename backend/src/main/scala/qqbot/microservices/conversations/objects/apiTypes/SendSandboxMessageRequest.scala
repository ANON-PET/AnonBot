package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.conversations.objects.{ClientRequestId, MessageContent}

final case class SendSandboxMessageRequest(
  botId: BotId,
  clientRequestId: ClientRequestId,
  content: MessageContent
)

object SendSandboxMessageRequest:
  given Encoder[SendSandboxMessageRequest] = deriveEncoder[SendSandboxMessageRequest]
  given Decoder[SendSandboxMessageRequest] = deriveDecoder[SendSandboxMessageRequest]
