package qqbot.infrastructure.system.objects.apiTypes

import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.model.ModelProviderMode

final case class GetConnectionStatusResponse(
  primaryModel: Option[ModelProviderMode],
  deepSeekKeyConfigured: Boolean,
  assistantDeepSeekKeyConfigured: Boolean,
  chatKeyStored: Boolean,
  assistantKeyStored: Boolean,
  ollamaCondenserEnabled: Boolean,
  qzonePublisherConfigured: Boolean,
  snowLumaWebUiPortReachable: Boolean,
  snowLumaHttpPortReachable: Boolean,
  snowLumaLaunchConfigured: Boolean,
  snowLumaManagedProcessRunning: Boolean,
  snowLumaManagedProcessOwnedByCurrentUser: Boolean
)

object GetConnectionStatusResponse:
  given Encoder[GetConnectionStatusResponse] = deriveEncoder[GetConnectionStatusResponse]
  given Decoder[GetConnectionStatusResponse] = deriveDecoder[GetConnectionStatusResponse]
