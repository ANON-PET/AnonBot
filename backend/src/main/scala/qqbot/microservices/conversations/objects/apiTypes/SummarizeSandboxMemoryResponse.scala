package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.conversations.objects.BotMemory

final case class SummarizeSandboxMemoryResponse(memory: Option[BotMemory])

object SummarizeSandboxMemoryResponse:
  given Encoder[SummarizeSandboxMemoryResponse] = deriveEncoder[SummarizeSandboxMemoryResponse]
  given Decoder[SummarizeSandboxMemoryResponse] = deriveDecoder[SummarizeSandboxMemoryResponse]
