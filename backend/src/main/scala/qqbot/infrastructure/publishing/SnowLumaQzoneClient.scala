package qqbot.infrastructure.publishing

import cats.effect.IO
import cats.syntax.all.*
import io.circe.Json
import io.circe.parser.parse
import qqbot.microservices.publishing.objects.{QzoneCommentDraft, QzonePostDraft, QzoneRemoteCommentId, QzoneRemoteCommentSummary, QzoneRemotePostId, QzoneRemotePostSummary, QzoneVisibility}
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.shared.model.BackendError

import java.net.URI
import java.net.http.{HttpClient, HttpRequest, HttpResponse}
import java.nio.charset.StandardCharsets
import java.time.Duration
import scala.util.Try

final case class SnowLumaQzoneClient private (
  baseUrl: URI,
  token: Option[String],
  expectedAccount: OneBotUserId
):
  def listPosts(target: OneBotUserId): IO[List[QzoneRemotePostSummary]] =
    for
      account <- loginAccount
      _ <- IO.raiseWhen(account != expectedAccount)(BackendError.Conflict("SnowLuma 登录账号与预设发布账号不一致"))
      response <- sendAction("get_qzone_msg_list", Json.obj(
        "target_uin" -> Json.fromLong(target.value), "pos" -> Json.fromInt(0), "num" -> Json.fromInt(20)
      ))
      items <- IO.fromEither(response.hcursor.downField("data").get[List[Json]]("msglist")
        .left.map(_ => BackendError.Conflict("SnowLuma 未返回说说列表")))
      posts <- IO.fromEither(items.traverse(readPost))
    yield posts

  def getPostDetail(target: OneBotUserId, postId: QzoneRemotePostId):
      IO[(QzoneRemotePostSummary, List[QzoneRemoteCommentSummary])] =
    for
      account <- loginAccount
      _ <- IO.raiseWhen(account != expectedAccount)(BackendError.Conflict("SnowLuma 登录账号与预设发布账号不一致"))
      response <- sendAction("get_qzone_msg_detail", Json.obj(
        "target_uin" -> Json.fromLong(target.value), "tid" -> Json.fromString(postId.value),
        "pos" -> Json.fromInt(0), "num" -> Json.fromInt(50)
      ))
      detail = response.hcursor.downField("data")
      remoteTid <- IO.fromEither(detail.get[String]("tid")
        .left.map(_ => BackendError.Conflict("SnowLuma 未返回说说 ID")))
      _ <- IO.raiseWhen(remoteTid != postId.value)(BackendError.Conflict("SnowLuma 返回的说说 ID 不一致"))
      content <- IO.fromEither(detail.get[String]("content")
        .left.map(_ => BackendError.Conflict("SnowLuma 未返回说说内容")))
      count <- IO.fromEither(detail.get[Int]("comment_num")
        .left.map(_ => BackendError.Conflict("SnowLuma 未返回评论数量")))
      rawComments <- IO.fromEither(detail.get[List[Json]]("comments")
        .left.map(_ => BackendError.Conflict("SnowLuma 未返回评论列表")))
      comments <- IO.fromEither(rawComments.traverse(readComment))
    yield (QzoneRemotePostSummary(postId, content, count), comments)

  private def readPost(value: Json): Either[BackendError, QzoneRemotePostSummary] =
    val cursor = value.hcursor
    for
      rawId <- cursor.get[String]("tid").left.map(_ => BackendError.Conflict("说说缺少 ID"))
      id <- QzoneRemotePostId.fromString(rawId).left.map(BackendError.Conflict.apply)
      content <- cursor.get[String]("content").left.map(_ => BackendError.Conflict("说说缺少内容"))
      count <- cursor.get[Int]("comment_num").left.map(_ => BackendError.Conflict("说说缺少评论数"))
    yield QzoneRemotePostSummary(id, content, count)

  private def readComment(value: Json): Either[BackendError, QzoneRemoteCommentSummary] =
    val cursor = value.hcursor
    for
      rawId <- cursor.get[String]("comment_id").left.map(_ => BackendError.Conflict("评论缺少 ID"))
      id <- QzoneRemoteCommentId.fromString(rawId).left.map(BackendError.Conflict.apply)
      author <- cursor.get[OneBotUserId]("uin").left.map(_ => BackendError.Conflict("评论缺少作者 QQ"))
      name <- cursor.get[String]("name").left.map(_ => BackendError.Conflict("评论缺少作者名称"))
      content <- cursor.get[String]("content").left.map(_ => BackendError.Conflict("评论缺少内容"))
    yield QzoneRemoteCommentSummary(id, author, name, content)

  def comment(draft: QzoneCommentDraft): IO[Option[QzoneRemoteCommentId]] =
    val fields = List(
      "tid" -> Json.fromString(draft.postId.value),
      "target_uin" -> Json.fromLong(draft.targetUin.value),
      "content" -> Json.fromString(draft.content.value)
    ) ++ draft.parentCommentId.toList.map(id => "comment_id" -> Json.fromString(id.value)) ++
      draft.parentAuthorUin.toList.map(id => "comment_uin" -> Json.fromLong(id.value))
    val body = Json.obj(fields*)
    for
      account <- loginAccount
      _ <- IO.raiseWhen(account != expectedAccount)(
        BackendError.Conflict("SnowLuma 登录账号与预设发布账号不一致")
      )
      response <- sendAction("comment_qzone", body)
      rawId = response.hcursor.downField("data").get[String]("comment_id").toOption
      remoteId <- IO.fromEither(rawId.traverse(raw => QzoneRemoteCommentId.fromString(raw)
        .left.map(BackendError.Conflict.apply)))
    yield remoteId

  private def loginAccount: IO[OneBotUserId] =
    sendAction("get_login_info", Json.obj()).flatMap(json => IO.fromEither(
      json.hcursor.downField("data").get[OneBotUserId]("user_id")
        .left.map(_ => BackendError.Conflict("无法确认 SnowLuma 登录的 QQ 账号"))
    ))

  def publish(post: QzonePostDraft): IO[QzoneRemotePostId] =
    val body = Json.obj(
      "content" -> Json.fromString(post.content.value),
      "ugc_right" -> Json.fromInt(QzoneVisibility.snowLumaValue(post.visibility))
    )
    for
      account <- loginAccount
      _ <- IO.raiseWhen(account != expectedAccount)(
        BackendError.Conflict("SnowLuma 登录账号与预设发布账号不一致")
      )
      response <- sendAction("send_qzone_msg", body)
      tid <- IO.fromEither(
        response.hcursor.downField("data").get[String]("tid")
          .left.map(_ => BackendError.Conflict("SnowLuma 未返回帖子 ID；请在 QQ 空间核对"))
          .flatMap(raw => QzoneRemotePostId.fromString(raw).left.map(BackendError.Conflict.apply))
      )
    yield tid

  private def sendAction(action: String, body: Json): IO[Json] =
    IO.blocking {
      val requestBuilder = HttpRequest.newBuilder(URI.create(baseUrl.toString + "/" + action))
        .timeout(Duration.ofSeconds(20))
        .header("Content-Type", "application/json")
      token.foreach(value => requestBuilder.header("Authorization", s"Bearer $value"))
      val request = requestBuilder.POST(HttpRequest.BodyPublishers.ofString(body.noSpaces)).build()
      val response = SnowLumaQzoneClient.http.send(
        request,
        HttpResponse.BodyHandlers.ofInputStream()
      )
      val stream = response.body()
      try
        val bytes = stream.readNBytes(65537)
        if bytes.length > 65536 then throw BackendError.Conflict("SnowLuma 响应过大")
        if response.statusCode() != 200 then
          throw BackendError.Conflict(s"SnowLuma 返回 HTTP ${response.statusCode()}；请核对是否已经发布")
        new String(bytes, StandardCharsets.UTF_8)
      finally stream.close()
    }.flatMap { rawResponse =>
      val envelope = for
        json <- parse(rawResponse).left.map(_ => "SnowLuma 响应不是 JSON")
        retcode <- json.hcursor.get[Int]("retcode").left.map(_ => "SnowLuma 未返回 retcode")
        _ <- if retcode == 0 then Right(()) else Left(s"SnowLuma 动作失败，retcode=$retcode")
      yield json
      IO.fromEither(envelope.left.map(BackendError.Conflict.apply))
    }

object SnowLumaQzoneClient:
  private val http = HttpClient.newBuilder()
    .connectTimeout(Duration.ofSeconds(5))
    .followRedirects(HttpClient.Redirect.NEVER)
    .build()

  def load: IO[Option[SnowLumaQzoneClient]] =
    IO.delay(sys.env.get("QQBOT_SNOWLUMA_HTTP_URL")).flatMap {
      case None => IO.pure(None)
      case Some(rawUrl) =>
        val parsed = sys.env.get("QQBOT_SNOWLUMA_HTTP_EXPECTED_QQ") match
          case None => Left(BackendError.Validation("必须配置 QQBOT_SNOWLUMA_HTTP_EXPECTED_QQ"))
          case Some(rawAccount) =>
            fromLocalConfig(
              rawUrl,
              rawAccount,
              sys.env.get("QQBOT_SNOWLUMA_HTTP_TOKEN").filter(_.nonEmpty)
            )
        IO.fromEither(parsed).map(Some.apply)
    }

  private[publishing] def fromLocalConfig(
    rawUrl: String,
    rawAccount: String,
    token: Option[String]
  ): Either[BackendError, SnowLumaQzoneClient] =
    Try(URI.create(rawUrl.stripSuffix("/"))).toEither
          .left.map(_ => BackendError.Validation("SnowLuma HTTP 地址无效"))
          .flatMap { uri =>
            val host = Option(uri.getHost).map(_.toLowerCase)
            if uri.getScheme != "http" ||
                !host.exists(Set("127.0.0.1", "localhost").contains) ||
                uri.getPort < 1 || uri.getPort > 65535 ||
                uri.getRawUserInfo != null || uri.getRawQuery != null ||
                uri.getRawFragment != null ||
                Option(uri.getPath).exists(path => path.nonEmpty && path != "/") then
              Left(BackendError.Validation("SnowLuma HTTP 必须是本机根地址和明确端口"))
            else
              rawAccount.toLongOption
                .toRight(BackendError.Validation("QQ 空间发布账号必须是 QQ 数字 ID"))
                .flatMap(value => OneBotUserId.fromLong(value)
                  .left.map(BackendError.Validation.apply))
                .map(account => SnowLumaQzoneClient(
                  URI.create(rawUrl.stripSuffix("/")),
                  token,
                  account
                ))
          }
