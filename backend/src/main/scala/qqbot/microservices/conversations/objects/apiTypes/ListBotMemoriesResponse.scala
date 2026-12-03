package qqbot.microservices.conversations.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.conversations.objects.BotMemory

final case class ListBotMemoriesResponse(memories: List[BotMemory])

object ListBotMemoriesResponse:
  given Encoder[ListBotMemoriesResponse] = deriveEncoder[ListBotMemoriesResponse]
  given Decoder[ListBotMemoriesResponse] = deriveDecoder[ListBotMemoriesResponse]
