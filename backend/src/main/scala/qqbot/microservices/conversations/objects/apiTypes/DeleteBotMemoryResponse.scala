package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.conversations.objects.BotMemoryId

final case class DeleteBotMemoryResponse(deletedMemoryId: BotMemoryId)

object DeleteBotMemoryResponse:
  given Encoder[DeleteBotMemoryResponse] = deriveEncoder[DeleteBotMemoryResponse]
  given Decoder[DeleteBotMemoryResponse] = deriveDecoder[DeleteBotMemoryResponse]
