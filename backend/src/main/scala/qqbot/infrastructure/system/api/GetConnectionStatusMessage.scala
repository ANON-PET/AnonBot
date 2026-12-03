package qqbot.infrastructure.system.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.model.ModelProviderMode
import qqbot.infrastructure.publishing.SnowLumaQzoneClient
import qqbot.infrastructure.system.{LocalServiceProbe, SnowLumaProcessManager}
import qqbot.infrastructure.system.objects.apiTypes.GetConnectionStatusResponse
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.accounts.objects.ModelKeyPurpose
import qqbot.microservices.accounts.tables.UserModelKeyTable.UserModelKeyTable

import java.sql.Connection

final case class GetConnectionStatusMessage(trustedUserId: UserId)
    extends APIMessage[GetConnectionStatusResponse]:
  override def plan(connection: Connection): IO[GetConnectionStatusResponse] =
    for
      environment <- IO.delay(sys.env)
      storedChat <- UserModelKeyTable.find(connection, trustedUserId, ModelKeyPurpose.Chat)
      storedAssistant <- UserModelKeyTable.find(connection, trustedUserId, ModelKeyPurpose.Assistant)
      publisher <- SnowLumaQzoneClient.load.attempt
      webUiPort <- LocalServiceProbe.hasListener(5099)
      httpPort <- LocalServiceProbe.hasListener(3000)
      launchConfigured <- SnowLumaProcessManager.configured
      managedRunning <- SnowLumaProcessManager.running
      managedOwned <- SnowLumaProcessManager.ownedBy(trustedUserId)
    yield
      val primary = environment.getOrElse("QQBOT_PRIMARY_MODEL_PROVIDER", "deepseek")
      GetConnectionStatusResponse(
        primaryModel = ModelProviderMode.fromString(primary).toOption,
        deepSeekKeyConfigured = storedChat.nonEmpty || environment.get("QQBOT_CHAT_DEEPSEEK_API_KEY")
          .orElse(environment.get("QQBOT_DEEPSEEK_API_KEY")).exists(_.trim.nonEmpty),
        assistantDeepSeekKeyConfigured = storedAssistant.nonEmpty || environment.get("QQBOT_ASSISTANT_DEEPSEEK_API_KEY").exists(_.trim.nonEmpty),
        chatKeyStored = storedChat.nonEmpty,
        assistantKeyStored = storedAssistant.nonEmpty,
        ollamaCondenserEnabled = environment.getOrElse("QQBOT_CONTEXT_CONDENSER", "ollama") == "ollama",
        qzonePublisherConfigured = publisher.toOption.flatten.isDefined,
        snowLumaWebUiPortReachable = webUiPort,
        snowLumaHttpPortReachable = httpPort,
        snowLumaLaunchConfigured = launchConfigured,
        snowLumaManagedProcessRunning = managedRunning,
        snowLumaManagedProcessOwnedByCurrentUser = managedOwned
      )
