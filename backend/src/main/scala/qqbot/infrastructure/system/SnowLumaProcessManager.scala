package qqbot.infrastructure.system

import cats.effect.IO
import io.circe.parser.parse
import qqbot.microservices.accounts.objects.UserId
import qqbot.shared.model.BackendError

import java.nio.file.{Files, Path}
import java.util.concurrent.TimeUnit

object SnowLumaProcessManager:
  private var managed: Option[(UserId, Process)] = None

  def configured: IO[Boolean] = IO.delay(sys.env.get("QQBOT_SNOWLUMA_HOME").exists(_.trim.nonEmpty))

  def running: IO[Boolean] = IO.blocking(synchronized {
    managed.exists(_._2.isAlive)
  })

  def ownedBy(userId: UserId): IO[Boolean] = IO.blocking(synchronized {
    managed.exists { case (owner, process) => owner == userId && process.isAlive }
  })

  def installationHome: IO[Path] = IO.blocking(validatedHome())

  def start(ownerId: UserId): IO[Boolean] =
    running.flatMap { alreadyRunning =>
      if alreadyRunning then startChecked(ownerId)
      else LocalServiceProbe.hasListener(5099).flatMap { occupied =>
        if occupied then IO.raiseError(BackendError.Conflict("本机 5099 端口已有服务；平台不会接管它"))
        else startChecked(ownerId)
      }
    }

  private def startChecked(ownerId: UserId): IO[Boolean] = IO.blocking(synchronized {
    val home = validatedHome()
    managed match
      case Some((owner, process)) if process.isAlive && owner != ownerId =>
        throw BackendError.Forbidden("SnowLuma 已由另一位创建者启动")
      case Some((_, process)) if process.isAlive => true
      case _ =>
        val node = home.resolve("node.exe")
        val entry = home.resolve("index.mjs")
        val process = new ProcessBuilder(node.toString, entry.toString)
          .directory(home.toFile)
          .redirectOutput(ProcessBuilder.Redirect.DISCARD)
          .redirectError(ProcessBuilder.Redirect.DISCARD)
          .start()
        if process.waitFor(500, TimeUnit.MILLISECONDS) then
          throw BackendError.Conflict("SnowLuma 启动后立即退出；请在本机检查安装目录与 QQ 环境")
        managed = Some(ownerId -> process)
        true
  })

  def stop(ownerId: UserId): IO[Boolean] = IO.blocking(synchronized {
    requireLocalWindows()
    managed match
      case Some((owner, process)) if process.isAlive && owner == ownerId =>
        process.destroy()
        if !process.waitFor(3, TimeUnit.SECONDS) then
          throw BackendError.Conflict("SnowLuma 未在三秒内正常退出；没有强制结束进程")
        managed = None
        true
      case Some((_, process)) if process.isAlive =>
        throw BackendError.Forbidden("只能停止自己启动的 SnowLuma 进程")
      case _ => throw BackendError.Conflict("只能停止本次后端启动的 SnowLuma 进程")
  })

  private def configuredHome(): Path =
    sys.env.get("QQBOT_SNOWLUMA_HOME").filter(_.trim.nonEmpty)
      .map(raw => Path.of(raw).toAbsolutePath.normalize())
      .getOrElse(throw BackendError.Conflict("启动后端时尚未配置 SnowLuma 安装目录"))

  private def validatedHome(): Path =
    requireLocalWindows()
    val home = configuredHome()
    val files = List("node.exe", "index.mjs", "release.json").map(home.resolve)
    if Files.isSymbolicLink(home) || !files.forall(path =>
        Files.isRegularFile(path, java.nio.file.LinkOption.NOFOLLOW_LINKS)
      ) then
      throw BackendError.Validation("SnowLuma 目录缺少 node.exe、index.mjs 或 release.json")
    val metadata = parse(Files.readString(home.resolve("release.json"))).toOption
    val supported = metadata.exists(json =>
      json.hcursor.get[String]("version").toOption.contains("2.4.0") &&
        json.hcursor.get[String]("target").toOption.contains("win32-x64")
    )
    if !supported then throw BackendError.Validation("只支持已核对的 SnowLuma 2.4.0 Windows x64 发布包")
    home

  private def requireLocalWindows(): Unit =
    if !System.getProperty("os.name").toLowerCase.contains("windows") ||
        !Set("127.0.0.1", "localhost").contains(sys.env.getOrElse("QQBOT_HOST", "")) then
      throw BackendError.Forbidden("SnowLuma 进程管理只在本机 Windows 后端启用")
