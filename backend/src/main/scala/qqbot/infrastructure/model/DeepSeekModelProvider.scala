package qqbot.infrastructure.model

import cats.effect.IO
import io.circe.Json
import qqbot.microservices.conversations.model.ModelProvider
import qqbot.microservices.conversations.objects.{
  GenerationFailureCode,
  MessageContent,
  ModelName,
  ModelProviderName
}
import qqbot.microservices.conversations.objects.model.{
  ModelMessageRole,
  ModelRequest,
  ModelResponse
}

import java.time.Duration

final class DeepSeekModelProvider(
  endpoint: ModelEndpoint,
  apiKey: ModelApiKey,
  override val modelName: ModelName
) extends ModelProvider:
  override val providerName: ModelProviderName = ModelProviderName.DeepSeek

  override def generate(request: ModelRequest): IO[ModelResponse] =
    val systemMessage = Json.obj(
      "role" -> Json.fromString("system"),
      "content" -> Json.fromString(request.systemPrompt.value)
    )
    val history = request.messages.map { message =>
      Json.obj(
        "role" -> Json.fromString(ModelMessageRole.toString(message.role)),
        "content" -> Json.fromString(message.content.value)
      )
    }
    val body = Json.obj(
      "model" -> Json.fromString(modelName.value),
      "messages" -> Json.fromValues(systemMessage :: history),
      "stream" -> Json.False,
      "thinking" -> Json.obj("type" -> Json.fromString("disabled")),
      "temperature" -> Json.fromDoubleOrNull(request.temperature.value),
      "max_tokens" -> Json.fromInt(request.maxOutputTokens.value)
    )

    ModelHttpClient
      .postJson(
        provider = providerName,
        model = modelName,
        endpoint = endpoint,
        headers = List("Authorization" -> s"Bearer ${apiKey.value}"),
        body = body,
        timeout = Duration.ofSeconds(90)
      )
      .flatMap { response =>
        val content = response.hcursor
          .downField("choices")
          .downArray
          .downField("message")
          .get[String]("content")
          .left
          .map(_.message)
          .flatMap(MessageContent.fromString)

        IO.fromEither(
          content.left.map(_ =>
            ModelHttpClient.failure(
              providerName,
              modelName,
              GenerationFailureCode.InvalidResponse,
              "DeepSeek 返回了空回复或未知结构",
              retryable = true
            )
          )
        ).map(message => ModelResponse(message, providerName, modelName))
      }
