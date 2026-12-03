package qqbot.infrastructure.model

import cats.effect.IO
import qqbot.microservices.conversations.model.ModelProvider
import qqbot.microservices.conversations.objects.{ModelName, ModelProviderName}
import qqbot.microservices.accounts.objects.{ModelKeyPurpose, UserId}
import qqbot.microservices.accounts.tables.UserModelKeyTable.UserModelKeyTable
import qqbot.shared.model.BackendError

import java.sql.Connection

object ModelProviderFactory:
  private val DefaultDeepSeekEndpoint =
    "https://api.deepseek.com/chat/completions"
  private val DefaultDeepSeekModel = "deepseek-flash"
  private val DefaultOllamaEndpoint = "http://127.0.0.1:11434/api/chat"
  private val DefaultOllamaModel = "qwen3:8b"

  def loadPrimary(connection: Connection, ownerId: UserId): IO[ModelProvider] =
    IO.delay(sys.env).flatMap { environment =>
      for
        mode <- parseMode(
          environment.getOrElse(
            "QQBOT_PRIMARY_MODEL_PROVIDER",
            "deepseek"
          )
        )
        provider <- mode match
          case ModelProviderMode.DeepSeek => buildDeepSeek(connection, ownerId, ModelKeyPurpose.Chat, environment)
          case ModelProviderMode.Ollama   => buildOllama(environment)
      yield provider
    }

  def loadContextCondenser: IO[Option[ModelProvider]] =
    IO.delay(sys.env).flatMap { environment =>
      environment.getOrElse("QQBOT_CONTEXT_CONDENSER", "ollama").trim.toLowerCase match
        case "ollama"  => buildOllama(environment).map(Some.apply)
        case "disabled" => IO.pure(None)
        case other =>
          IO.raiseError(
            BackendError.Validation(
              s"Unsupported context condenser: $other. Use ollama or disabled"
            )
          )
    }

  def loadAssistant(connection: Connection, ownerId: UserId): IO[ModelProvider] =
    IO.delay(sys.env).flatMap(environment =>
      buildDeepSeek(connection, ownerId, ModelKeyPurpose.Assistant, environment)
    )

  def resolveDeepSeekKey(
    connection: Connection,
    ownerId: UserId,
    purpose: ModelKeyPurpose
  ): IO[Option[ModelApiKey]] =
    UserModelKeyTable.find(connection, ownerId, purpose).flatMap {
      case Some(protectedKey) => ModelKeyCipher.reveal(protectedKey).map(Some.apply)
      case None => IO.delay {
        val environment = sys.env
        val raw = purpose match
          case ModelKeyPurpose.Chat => environment.get("QQBOT_CHAT_DEEPSEEK_API_KEY")
            .orElse(environment.get("QQBOT_DEEPSEEK_API_KEY"))
          case ModelKeyPurpose.Assistant => environment.get("QQBOT_ASSISTANT_DEEPSEEK_API_KEY")
        raw.flatMap(value => ModelApiKey.fromString(value).toOption)
      }
    }

  private def buildDeepSeek(
    connection: Connection,
    ownerId: UserId,
    purpose: ModelKeyPurpose,
    environment: Map[String, String]
  ): IO[ModelProvider] =
    for
      endpoint <- parseEndpoint(
        environment.getOrElse("QQBOT_DEEPSEEK_URL", DefaultDeepSeekEndpoint)
      )
      model <- parseModelName(
        environment.getOrElse("QQBOT_DEEPSEEK_MODEL", DefaultDeepSeekModel)
      )
      key <- resolveDeepSeekKey(connection, ownerId, purpose)
    yield key match
      case Some(apiKey) => DeepSeekModelProvider(endpoint, apiKey, model)
      case None =>
        UnavailableModelProvider(
          ModelProviderName.DeepSeek,
          model,
          "DeepSeek API Key 未配置，请在连接与设置页保存对应 Key"
        )

  private def buildOllama(
    environment: Map[String, String]
  ): IO[ModelProvider] =
    for
      endpoint <- parseEndpoint(
        environment.getOrElse("QQBOT_OLLAMA_URL", DefaultOllamaEndpoint)
      )
      model <- parseModelName(
        environment.getOrElse("QQBOT_OLLAMA_MODEL", DefaultOllamaModel)
      )
    yield OllamaModelProvider(endpoint, model)

  private def parseMode(raw: String): IO[ModelProviderMode] =
    IO.fromEither(
      ModelProviderMode
        .fromString(raw)
        .left
        .map(BackendError.Validation.apply)
    )

  private def parseEndpoint(raw: String): IO[ModelEndpoint] =
    IO.fromEither(
      ModelEndpoint
        .fromString(raw)
        .left
        .map(BackendError.Validation.apply)
    )

  private def parseModelName(raw: String): IO[ModelName] =
    IO.fromEither(
      ModelName
        .fromString(raw)
        .left
        .map(BackendError.Validation.apply)
    )
