package qqbot.infrastructure.research

import cats.effect.IO
import io.circe.Json
import io.circe.parser.parse
import qqbot.microservices.research.objects.*
import qqbot.shared.model.BackendError

import java.io.{ByteArrayOutputStream, OutputStream}
import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Path}
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

object ResearchMentionPublisher:
  def configuredPlatforms: IO[List[ResearchPlatform]] = IO.delay {
    List(
      Option.when(sys.env.get("QQBOT_BILIBILI_OPENCLI_ENABLED").contains("true") &&
        sys.env.get("QQBOT_BILIBILI_BOT_UID").exists(_.matches("[1-9][0-9]{0,18}")) &&
        openCliCommand.isRight)(ResearchPlatform.Bilibili),
      Option.when(sys.env.get("QQBOT_XHH_CLI_ENABLED").contains("true") &&
        sys.env.get("QQBOT_XHH_BOT_ID").exists(_.matches("[1-9][0-9]{0,18}")) &&
        heyboxCommand.isRight)(ResearchPlatform.Heybox)
    ).flatten
  }

  def publish(draft: ResearchMentionDraft): IO[ResearchRemoteCommentId] =
    draft.platform match
      case ResearchPlatform.Bilibili => publishBilibili(draft)
      case ResearchPlatform.Heybox => publishHeybox(draft)
      case ResearchPlatform.Douyin => IO.raiseError(BackendError.Validation("抖音不支持公开 @ 评论"))

  private def publishBilibili(draft: ResearchMentionDraft): IO[ResearchRemoteCommentId] =
    for
      _ <- IO.raiseUnless(sys.env.get("QQBOT_BILIBILI_OPENCLI_ENABLED").contains("true"))(
        BackendError.Conflict("B站公开评论插件未启用")
      )
      video <- IO.fromEither(BilibiliVideoId.fromSourceUrl(draft.sourceUrl)
        .left.map(BackendError.Validation.apply))
      expected <- IO.fromEither(sys.env.get("QQBOT_BILIBILI_BOT_UID")
        .toRight(BackendError.Conflict("未设置 B站 Bot 账号 UID")))
      identity <- runOpenCli(List("bilibili", "me", "-f", "json"))
      account <- IO.fromEither(firstRecord(identity, "OpenCLI 未返回当前 B站账号"))
      actual <- IO.fromEither(account.hcursor.get[Long]("uid")
        .map(_.toString).orElse(account.hcursor.get[String]("uid"))
        .left.map(_ => BackendError.Conflict("OpenCLI 未返回当前 B站账号 UID")))
      _ <- IO.raiseWhen(actual != expected)(
        BackendError.Conflict("Edge 中登录的 B站账号不是预设 Bot 账号")
      )
      _ <- IO.raiseWhen(draft.displayName.value.exists(_.isWhitespace))(
        BackendError.Conflict("当前 OpenCLI 不能可靠解析含空格的 B站 @ 名称")
      )
      users <- runOpenCli(List("bilibili", "search", draft.displayName.value,
        "--type", "user", "--limit", "20", "-f", "json"))
      firstUser <- IO.fromEither(users.asArray.flatMap(_.headOption)
        .toRight(BackendError.Conflict("无法核对 B站被 @ 账号")))
      recipientId <- IO.fromEither(firstUser.hcursor.get[String]("mid")
        .orElse(firstUser.hcursor.get[Long]("mid").map(_.toString))
        .left.map(_ => BackendError.Conflict("B站搜索结果没有用户 ID")))
      recipientName <- IO.fromEither(firstUser.hcursor.get[String]("title")
        .left.map(_ => BackendError.Conflict("B站搜索结果没有用户名称")))
      _ <- IO.raiseUnless(recipientId == draft.accountId.value &&
        recipientName == draft.displayName.value)(
        BackendError.Conflict("B站搜索首位用户与预设的被 @ 账号不一致")
      )
      response <- runOpenCli(List("bilibili", "comment", video.value, draft.text.value,
        "--execute", "-f", "json"))
      posted <- IO.fromEither(firstRecord(response, "OpenCLI 没有返回评论记录；请到 B站核对"))
      rawId <- IO.fromEither(posted.hcursor.get[String]("rpid")
        .orElse(posted.hcursor.get[Long]("rpid").map(_.toString))
        .left.map(_ => BackendError.Conflict("OpenCLI 未返回评论 ID；请去 B站核对")))
      remoteId <- IO.fromEither(ResearchRemoteCommentId.fromString(rawId)
        .left.map(BackendError.Conflict.apply))
    yield remoteId

  private def firstRecord(value: Json, error: String): Either[BackendError, Json] =
    value.asArray.flatMap(_.headOption).orElse(Option.when(value.isObject)(value))
      .toRight(BackendError.Conflict(error))

  private def runOpenCli(arguments: List[String]): IO[Json] =
    IO.fromEither(openCliCommand).flatMap(command => runLocalCli(command, arguments, "OpenCLI"))

  private def runHeyboxCli(arguments: List[String]): IO[Json] =
    IO.fromEither(heyboxCommand).flatMap(command => runLocalCli(command, arguments, "小黑盒 CLI"))

  private def runLocalCli(command: List[String], arguments: List[String], label: String): IO[Json] = IO.blocking {
    val processBuilder = new ProcessBuilder((command ++ arguments)*)
    processBuilder.redirectErrorStream(false)
    val inherited = processBuilder.environment()
    val allowed = Set("PATH", "PATHEXT", "SystemRoot", "ComSpec", "USERPROFILE", "APPDATA",
      "LOCALAPPDATA", "TEMP", "TMP", "HOME", "OPENCLI_BROWSER", "XHH_OPERATOR_HOME")
    val preserved = allowed.toList.flatMap(key => Option(inherited.get(key)).map(key -> _))
    inherited.clear()
    preserved.foreach { case (key, value) => inherited.put(key, value) }
    val process = processBuilder.start()
    val output = new ByteArrayOutputStream()
    val readerFailure = new AtomicReference[Throwable](null)
    val reader = Thread.ofVirtual().start(() => {
      try
        val input = process.getInputStream
        val chunk = new Array[Byte](4096)
        var read = input.read(chunk)
        while read != -1 do
          if output.size() <= 65536 then output.write(chunk, 0, read)
          read = input.read(chunk)
      catch case error: Throwable => readerFailure.set(error)
    })
    val errorReader = Thread.ofVirtual().start(() => {
      try process.getErrorStream.transferTo(OutputStream.nullOutputStream())
      catch case error: Throwable => readerFailure.set(error)
    })
    val completed = process.waitFor(60, TimeUnit.SECONDS)
    if !completed then
      process.destroyForcibly()
      reader.join(1000)
      errorReader.join(1000)
      throw BackendError.Conflict(s"$label 超时；先在原帖核对是否已经发出评论")
    reader.join(1000)
    errorReader.join(1000)
    if reader.isAlive || errorReader.isAlive || readerFailure.get() != null ||
        output.size() > 65536 || process.exitValue() != 0 then
      throw BackendError.Conflict(s"$label 失败或结果不明；先在原帖核对")
    val text = output.toString(StandardCharsets.UTF_8)
    parse(text).fold(_ => throw BackendError.Conflict(s"$label 回执不是 JSON；先在原帖核对"), identity)
  }.handleErrorWith {
    case error: BackendError => IO.raiseError(error)
    case _ => IO.raiseError(BackendError.Conflict(s"$label 未就绪；检查本机安装和 Bot 账号登录"))
  }

  private def openCliCommand: Either[BackendError, List[String]] =
    if System.getProperty("os.name").toLowerCase.contains("win") then
      sys.env.get("QQBOT_OPENCLI_ENTRY") match
        case Some(raw) if raw.endsWith(".js") && Files.isRegularFile(Path.of(raw)) =>
          Right(List("node", raw))
        case _ => Left(BackendError.Conflict("Windows 需要 OpenCLI 的 JavaScript 入口路径"))
    else Right(List("opencli"))

  private def publishHeybox(draft: ResearchMentionDraft): IO[ResearchRemoteCommentId] =
    for
      _ <- IO.raiseUnless(sys.env.get("QQBOT_XHH_CLI_ENABLED").contains("true"))(
        BackendError.Conflict("小黑盒网页发送器未启用")
      )
      link <- IO.fromEither(HeyboxLinkId.fromSourceUrl(draft.sourceUrl)
        .left.map(BackendError.Validation.apply))
      expected <- IO.fromEither(sys.env.get("QQBOT_XHH_BOT_ID")
        .toRight(BackendError.Conflict("未设置小黑盒 Bot 账号 ID")))
      identity <- runHeyboxCli(List("auth", "status"))
      loggedIn <- IO.fromEither(identity.hcursor.get[Boolean]("authenticated")
        .left.map(_ => BackendError.Conflict("小黑盒 CLI 未确认网页登录状态")))
      actual <- IO.fromEither(identity.hcursor.get[String]("user_id")
        .orElse(identity.hcursor.get[Long]("user_id").map(_.toString))
        .left.map(_ => BackendError.Conflict("小黑盒 CLI 未返回当前账号 ID")))
      _ <- IO.raiseUnless(loggedIn && actual == expected)(
        BackendError.Conflict("小黑盒网页登录账号不是预设 Bot 账号")
      )
      response <- runHeyboxCli(List("comment", "create", link.value, "--text", draft.text.value))
      _ <- IO.raiseUnless(response.hcursor.get[Boolean]("accepted").toOption.contains(true) &&
        response.hcursor.get[Boolean]("verified").toOption.contains(true))(
        BackendError.Conflict("小黑盒评论未完成读回验证；请到原帖核对")
      )
      rawId <- IO.fromEither(response.hcursor.get[String]("comment_id")
        .orElse(response.hcursor.get[Long]("comment_id").map(_.toString))
        .left.map(_ => BackendError.Conflict("小黑盒 CLI 未返回评论 ID；请到原帖核对")))
      remoteId <- IO.fromEither(ResearchRemoteCommentId.fromString(rawId)
        .left.map(BackendError.Conflict.apply))
    yield remoteId

  private def heyboxCommand: Either[BackendError, List[String]] =
    if System.getProperty("os.name").toLowerCase.contains("win") then
      sys.env.get("QQBOT_XHH_CLI_PATH") match
        case Some(raw) if raw.toLowerCase.endsWith(".exe") && Files.isRegularFile(Path.of(raw)) =>
          Right(List(raw))
        case _ => Left(BackendError.Conflict("Windows 需要小黑盒 CLI 可执行文件路径"))
    else Right(List("xiaoheihe-cli"))
