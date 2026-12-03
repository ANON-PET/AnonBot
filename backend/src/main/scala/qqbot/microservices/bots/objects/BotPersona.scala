package qqbot.microservices.bots.objects

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}

final case class BotPersona(
  background: PersonaBackground,
  personality: PersonalityDescription,
  speakingStyle: SpeakingStyle,
  groupRole: GroupRoleDescription,
  systemPrompt: SystemPrompt
)

object BotPersona:
  val empty: BotPersona = BotPersona(
    PersonaBackground.empty,
    PersonalityDescription.empty,
    SpeakingStyle.empty,
    GroupRoleDescription.empty,
    SystemPrompt.empty
  )

  given Encoder[BotPersona] = deriveEncoder[BotPersona]
  given Decoder[BotPersona] = deriveDecoder[BotPersona]
