package qqbot.infrastructure.model

import cats.effect.IO
import io.circe.{Json, parser}
import qqbot.microservices.conversations.objects.{
  GenerationFailureCode,
  GenerationFailureMessage,
  ModelName,
  ModelProviderName
}
import qqbot.microservices.conversations.objects.model.ModelProviderFailure

import java.net.ConnectException
import java.net.http.{HttpClient, HttpRequest, HttpResponse, HttpTimeoutException}
import java.time.Duration

private[model] object ModelHttpClient:
  private val client =
    HttpClient
      .newBuilder()
      .connectTimeout(Duration.ofSeconds(5))
      .build()

  def postJson(
    provider: ModelProviderName,
    model: ModelName,
    endpoint: ModelEndpoint,
    headers: List[(String, String)],
    body: Json,
    timeout: Duration
  ): IO[Json] =
    val requestBuilder = HttpRequest
      .newBuilder(endpoint.value)
      .timeout(timeout)
      .header("Content-Type", "application/json")

    headers.foreach((name, value) => requestBuilder.header(name, value))

    val request = requestBuilder
      .POST(HttpRequest.BodyPublishers.ofString(body.noSpaces))
      .build()

    IO.blocking(
      client.send(request, HttpResponse.BodyHandlers.ofString())
    ).handleErrorWith {
      case _: HttpTimeoutException =>
        IO.raiseError(
          failure(
            provider,
            model,
            GenerationFailureCode.Timeout,
            "模型响应超时，可以稍后重试",
            retryable = true
          )
        )
      case _: ConnectException =>
        IO.raiseError(
          failure(
            provider,
            model,
            GenerationFailureCode.ProviderUnavailable,
            "无法连接模型服务，请检查服务是否启动",
            retryable = true
          )
        )
      case _: java.io.IOException =>
        IO.raiseError(
          failure(
            provider,
            model,
            GenerationFailureCode.ProviderUnavailable,
            "模型服务暂时不可用，可以稍后重试",
            retryable = true
          )
        )
    }.flatMap { response =>
      val statusCode = response.statusCode()
      if statusCode >= 200 && statusCode < 300 then
        IO.fromEither(
          parser
            .parse(response.body())
            .left
            .map(_ =>
              failure(
                provider,
                model,
                GenerationFailureCode.InvalidResponse,
                "模型返回了无法解析的响应",
                retryable = true
              )
            )
        )
      else
        val (code, message, retryable) =
          statusCode match
            case 401 | 403 =>
              (
                GenerationFailureCode.InvalidApiKey,
                "模型访问凭据无效，请更新后端 API Key 后再试",
                false
              )
            case 402 =>
              (
                GenerationFailureCode.InsufficientBalance,
                "模型账户余额不足，请检查服务商账户",
                false
              )
            case 429 =>
              (
                GenerationFailureCode.RateLimited,
                "模型请求过于频繁，可以稍后重试",
                true
              )
            case value if value >= 500 =>
              (
                GenerationFailureCode.ProviderUnavailable,
                "模型服务暂时不可用，可以稍后重试",
                true
              )
            case _ =>
              (
                GenerationFailureCode.RequestRejected,
                "模型服务拒绝了请求，请检查模型名称、端点和请求配置",
                false
              )

        IO.raiseError(failure(provider, model, code, message, retryable))
    }

  def failure(
    provider: ModelProviderName,
    model: ModelName,
    code: GenerationFailureCode,
    message: String,
    retryable: Boolean
  ): ModelProviderFailure =
    ModelProviderFailure(
      provider = provider,
      model = model,
      code = code,
      publicMessage = GenerationFailureMessage(message),
      retryable = retryable
    )
