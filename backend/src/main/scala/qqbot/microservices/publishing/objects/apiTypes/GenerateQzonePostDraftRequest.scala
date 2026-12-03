package qqbot.microservices.publishing.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.bots.objects.BotId
import qqbot.microservices.publishing.objects.QzonePostBrief

final case class GenerateQzonePostDraftRequest(botId: BotId, brief: QzonePostBrief)

object GenerateQzonePostDraftRequest:
  given Encoder[GenerateQzonePostDraftRequest] = deriveEncoder[GenerateQzonePostDraftRequest]
  given Decoder[GenerateQzonePostDraftRequest] = deriveDecoder[GenerateQzonePostDraftRequest]
