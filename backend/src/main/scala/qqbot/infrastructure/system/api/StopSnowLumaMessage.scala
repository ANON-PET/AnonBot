package qqbot.infrastructure.system.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.system.SnowLumaProcessManager
import qqbot.infrastructure.system.objects.apiTypes.SnowLumaProcessResponse
import qqbot.microservices.accounts.objects.UserId
import java.sql.Connection

final case class StopSnowLumaMessage(trustedUserId: UserId) extends APIMessage[SnowLumaProcessResponse]:
  override def plan(_connection: Connection): IO[SnowLumaProcessResponse] =
    SnowLumaProcessManager.stop(trustedUserId).map(SnowLumaProcessResponse.apply)
