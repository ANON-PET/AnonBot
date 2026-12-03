package qqbot.microservices.research.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.microservices.research.objects.{
  ResearchSourceText,
  ResearchSourceUrl,
  ResearchTitle
}

final case class CreateResearchDigestRequest(
  sourceUrl: ResearchSourceUrl,
  title: ResearchTitle,
  sourceText: ResearchSourceText
)

object CreateResearchDigestRequest:
  given Encoder[CreateResearchDigestRequest] = deriveEncoder[CreateResearchDigestRequest]
  given Decoder[CreateResearchDigestRequest] = deriveDecoder[CreateResearchDigestRequest]
