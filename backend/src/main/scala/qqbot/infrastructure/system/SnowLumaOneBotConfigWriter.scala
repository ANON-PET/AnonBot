package qqbot.infrastructure.system

import cats.effect.IO
import io.circe.{Json, JsonObject}
import io.circe.parser.parse
import qqbot.microservices.deployments.objects.{ConnectorAccessToken, ConnectorWebSocketUrl}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.shared.model.BackendError

import java.nio.charset.StandardCharsets
import java.nio.file.{AtomicMoveNotSupportedException, Files, LinkOption, Path, StandardCopyOption}
import java.util.UUID

object SnowLumaOneBotConfigWriter:
  private val clientName = "anon-bot-platform"
  private val maxConfigBytes = 1024 * 1024

  def write(
    account: OneBotUserId,
    token: ConnectorAccessToken,
    url: ConnectorWebSocketUrl
  ): IO[Unit] =
    for
      home <- SnowLumaProcessManager.installationHome
      managed <- SnowLumaProcessManager.running
      listening <- LocalServiceProbe.hasListener(5099)
      _ <- IO.raiseWhen(managed || listening)(
        BackendError.Conflict("请先停止 SnowLuma，再写入 OneBot 配置并重新启动")
      )
      _ <- IO.blocking(writeStopped(home, account, token, url))
    yield ()

  private def writeStopped(
    home: Path,
    account: OneBotUserId,
    token: ConnectorAccessToken,
    url: ConnectorWebSocketUrl
  ): Unit =
    val configDir = home.resolve("config")
    if Files.isSymbolicLink(configDir) then
      throw BackendError.Validation("SnowLuma config 目录不能是符号链接")
    Files.createDirectories(configDir)
    val target = configDir.resolve(s"onebot_${account.value}.json")
    if Files.isSymbolicLink(target) then
      throw BackendError.Validation("SnowLuma OneBot 配置文件不能是符号链接")
    val exists = Files.exists(target, LinkOption.NOFOLLOW_LINKS)
    if exists && !Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) then
      throw BackendError.Validation("SnowLuma OneBot 配置路径不是普通文件")
    if exists && Files.size(target) > maxConfigBytes then
      throw BackendError.Validation("SnowLuma OneBot 配置文件超过 1 MB，请手动检查")

    val original = if exists then Some(Files.readString(target)) else None
    val merged = merge(original, token, url)
    if original.contains(merged) then return

    if exists then
      val backup = configDir.resolve(s"onebot_${account.value}.json.bak.${UUID.randomUUID()}")
      Files.copy(target, backup, StandardCopyOption.COPY_ATTRIBUTES)

    val temporary = Files.createTempFile(configDir, s".onebot_${account.value}.", ".tmp")
    try
      Files.writeString(temporary, merged, StandardCharsets.UTF_8)
      try
        Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
      catch
        case _: AtomicMoveNotSupportedException =>
          Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING)
    finally Files.deleteIfExists(temporary)

  private[system] def merge(
    original: Option[String],
    token: ConnectorAccessToken,
    url: ConnectorWebSocketUrl
  ): String =
    val root = original match
      case Some(raw) =>
        parse(raw).toOption.flatMap(_.asObject).getOrElse(
          throw BackendError.Validation("SnowLuma OneBot 配置不是有效的 JSON 对象")
        )
      case None => JsonObject("mode" -> Json.fromString("overlay"))

    val networks = root("networks") match
      case Some(value) => value.asObject.getOrElse(
        throw BackendError.Validation("SnowLuma networks 必须是 JSON 对象")
      )
      case None => JsonObject.empty

    def clients(container: JsonObject): Vector[Json] =
      container("wsClients") match
        case Some(value) => value.asArray.map(_.toVector).getOrElse(
          throw BackendError.Validation("SnowLuma wsClients 必须是数组")
        )
        case None => Vector.empty

    def keepOtherConnections(values: Vector[Json]): Vector[Json] =
      values.filterNot(_.hcursor.get[String]("name").toOption.contains(clientName))

    val connector = Json.obj(
      "name" -> Json.fromString(clientName),
      "enabled" -> Json.True,
      "url" -> Json.fromString(url.value),
      "role" -> Json.fromString("Universal"),
      "accessToken" -> Json.fromString(token.value),
      "messageFormat" -> Json.fromString("array"),
      "reportSelfMessage" -> Json.False,
      "reconnectIntervalMs" -> Json.fromInt(5000)
    )
    val updatedNetworks = networks.add(
      "wsClients",
      Json.fromValues(keepOtherConnections(clients(networks)) :+ connector)
    )
    val withoutLegacyConnector = root("wsClients") match
      case Some(_) => root.add("wsClients", Json.fromValues(keepOtherConnections(clients(root))))
      case None => root
    Json.fromJsonObject(withoutLegacyConnector.add("networks", Json.fromJsonObject(updatedNetworks)))
      .spaces2
