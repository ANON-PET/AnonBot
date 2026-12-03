package qqbot.infrastructure.system.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.model.{ModelApiKey, ModelKeyCipher}
import qqbot.infrastructure.system.objects.apiTypes.SaveModelKeyResponse
import qqbot.microservices.accounts.objects.{ModelKeyPurpose, UserId}
import qqbot.microservices.accounts.tables.UserModelKeyTable.UserModelKeyTable

import java.sql.Connection

final case class SaveModelKeyMessage(
  trustedUserId: UserId,
  purpose: ModelKeyPurpose,
  apiKey: ModelApiKey
) extends APIMessage[SaveModelKeyResponse]:
  override def plan(connection: Connection): IO[SaveModelKeyResponse] =
    for
      protectedKey <- ModelKeyCipher.protect(apiKey)
      _ <- UserModelKeyTable.upsert(connection, trustedUserId, purpose, protectedKey)
    yield SaveModelKeyResponse(purpose, configured = true)
