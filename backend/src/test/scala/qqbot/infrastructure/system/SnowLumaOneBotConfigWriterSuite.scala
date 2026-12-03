package qqbot.infrastructure.system

import io.circe.parser.parse
import munit.FunSuite
import qqbot.microservices.deployments.objects.{ConnectorAccessToken, ConnectorWebSocketUrl}

final class SnowLumaOneBotConfigWriterSuite extends FunSuite:
  private val token = ConnectorAccessToken.fromString("a" * 40).toOption.get
  private val url = ConnectorWebSocketUrl.localDefault

  test("existing listeners and unrelated reverse connections survive token updates") {
    val original =
      """{"mode":"snapshot","networks":{"httpServers":[{"name":"keep-http","port":3000}],"wsClients":[{"name":"other-app","url":"ws://localhost:9000"},{"name":"anon-bot-platform","accessToken":"old"}]},"historySync":{"enabled":true}}"""
    val merged = parse(SnowLumaOneBotConfigWriter.merge(Some(original), token, url)).toOption.get
    val networks = merged.hcursor.downField("networks")
    assertEquals(networks.get[Vector[io.circe.Json]]("httpServers").toOption.get.size, 1)
    val clients = networks.get[Vector[io.circe.Json]]("wsClients").toOption.get
    assertEquals(clients.size, 2)
    assertEquals(clients.head.hcursor.get[String]("name").toOption, Some("other-app"))
    assertEquals(clients.last.hcursor.get[String]("accessToken").toOption, Some(token.value))
    assertEquals(merged.hcursor.downField("historySync").get[Boolean]("enabled").toOption, Some(true))
  }

  test("legacy top-level connector cannot override the new nested connector") {
    val original = """{"wsClients":[{"name":"anon-bot-platform","accessToken":"old"}]}"""
    val merged = parse(SnowLumaOneBotConfigWriter.merge(Some(original), token, url)).toOption.get
    assertEquals(merged.hcursor.get[Vector[io.circe.Json]]("wsClients").toOption.get.size, 0)
    val clients = merged.hcursor.downField("networks").get[Vector[io.circe.Json]]("wsClients").toOption.get
    assertEquals(clients.size, 1)
    assertEquals(clients.head.hcursor.get[String]("accessToken").toOption, Some(token.value))
  }

  test("malformed existing connection list is rejected before writing") {
    intercept[qqbot.shared.model.BackendError.Validation] {
      SnowLumaOneBotConfigWriter.merge(Some("""{"networks":{"wsClients":{}}}"""), token, url)
    }
  }
