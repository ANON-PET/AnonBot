package qqbot.infrastructure.model

import cats.effect.IO

import java.net.URI
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.time.Duration

object DeepSeekKeyVerifier:
  private val endpoint = URI.create("https://api.deepseek.com/models")
  private val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()

  def verify(apiKey: ModelApiKey): IO[(Boolean, String)] =
    val request = HttpRequest.newBuilder(endpoint)
      .timeout(Duration.ofSeconds(12))
      .header("Authorization", s"Bearer ${apiKey.value}")
      .GET()
      .build()
    IO.blocking(client.send(request, HttpResponse.BodyHandlers.discarding()))
      .map(response => response.statusCode() match
        case 200 => (true, "DeepSeek 已接受这个 Key")
        case 401 | 403 => (false, "DeepSeek 拒绝了这个 Key，请检查是否填错或已失效")
        case 402 => (false, "Key 可访问，但 DeepSeek 账户余额不足")
        case 429 => (false, "DeepSeek 请求过于频繁，请稍后再试")
        case code if code >= 500 => (false, "DeepSeek 服务暂时不可用，请稍后再试")
        case _ => (false, "DeepSeek 未确认这个 Key，请稍后重试")
      )
      .handleErrorWith(_ => IO.pure((false, "无法连接 DeepSeek，请检查网络后重试")))
