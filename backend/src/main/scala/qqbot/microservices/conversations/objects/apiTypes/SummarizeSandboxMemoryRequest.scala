package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId

final case class SummarizeSandboxMemoryRequest(botId: BotId)

object SummarizeSandboxMemoryRequest:
  given Encoder[SummarizeSandboxMemoryRequest] = deriveEncoder[SummarizeSandboxMemoryRequest]
  given Decoder[SummarizeSandboxMemoryRequest] = deriveDecoder[SummarizeSandboxMemoryRequest]
