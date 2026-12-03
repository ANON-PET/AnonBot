package qqbot.infrastructure.system.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.model.{DeepSeekKeyVerifier, ModelProviderFactory}
import qqbot.infrastructure.system.objects.apiTypes.TestModelKeyResponse
import qqbot.microservices.accounts.objects.{ModelKeyPurpose, UserId}

import java.sql.Connection

final case class TestModelKeyMessage(
  trustedUserId: UserId,
  purpose: ModelKeyPurpose
) extends APIMessage[TestModelKeyResponse]:
  override def plan(connection: Connection): IO[TestModelKeyResponse] =
    ModelProviderFactory.resolveDeepSeekKey(connection, trustedUserId, purpose).flatMap {
      case Some(apiKey) =>
        DeepSeekKeyVerifier.verify(apiKey).map { result =>
          TestModelKeyResponse(purpose, result._1, result._2)
        }
      case None => IO.pure(TestModelKeyResponse(purpose, false, "请先保存这一用途的 Key"))
    }
