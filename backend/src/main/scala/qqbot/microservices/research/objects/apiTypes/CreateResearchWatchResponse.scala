package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchWatch

final case class CreateResearchWatchResponse(watch: ResearchWatch)

object CreateResearchWatchResponse:
  given Encoder[CreateResearchWatchResponse] = deriveEncoder[CreateResearchWatchResponse]
  given Decoder[CreateResearchWatchResponse] = deriveDecoder[CreateResearchWatchResponse]
