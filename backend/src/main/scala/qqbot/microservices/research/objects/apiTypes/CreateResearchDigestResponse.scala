package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.ResearchItem

final case class CreateResearchDigestResponse(item: ResearchItem)

object CreateResearchDigestResponse:
  given Encoder[CreateResearchDigestResponse] = deriveEncoder[CreateResearchDigestResponse]
  given Decoder[CreateResearchDigestResponse] = deriveDecoder[CreateResearchDigestResponse]
