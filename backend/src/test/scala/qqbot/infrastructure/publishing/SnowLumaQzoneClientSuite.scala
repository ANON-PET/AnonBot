package qqbot.infrastructure.publishing

import cats.effect.unsafe.implicits.global
import com.sun.net.httpserver.{HttpExchange, HttpServer}
import munit.FunSuite
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.deployments.objects.onebot.OneBotUserId
import qqbot.microservices.publishing.objects.*
import qqbot.shared.model.Timestamp

import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.concurrent.atomic.AtomicInteger

final class SnowLumaQzoneClientSuite extends FunSuite:
  test("a different logged-in QQ account never receives a publish request") {
    val publishCalls = new AtomicInteger(0)
    withServer(
      loginBody = """{"retcode":0,"data":{"user_id":222}}""",
      publishBody = """{"retcode":0,"data":{"tid":"published-1"}}""",
      publishCalls
    ) { port =>
      val client = SnowLumaQzoneClient.fromLocalConfig(
        s"http://127.0.0.1:$port", "111", None
      ).toOption.getOrElse(fail("Expected valid local configuration"))
      assert(client.publish(samplePost).attempt.unsafeRunSync().isLeft)
      assertEquals(publishCalls.get(), 0)
    }
  }

  test("a successful HTTP response without a successful business result is rejected") {
    val publishCalls = new AtomicInteger(0)
    withServer(
      loginBody = """{"retcode":0,"data":{"user_id":111}}""",
      publishBody = """{"retcode":1404,"message":"failed","data":{}}""",
      publishCalls
    ) { port =>
      val client = SnowLumaQzoneClient.fromLocalConfig(
        s"http://127.0.0.1:$port", "111", None
      ).toOption.getOrElse(fail("Expected valid local configuration"))
      assert(client.publish(samplePost).attempt.unsafeRunSync().isLeft)
      assertEquals(publishCalls.get(), 1)
    }
  }

  test("a different QQ account cannot send a comment") {
    val calls = new AtomicInteger(0)
    withCommentServer("""{"retcode":0,"data":{"user_id":222}}""", calls) { port =>
      val client = SnowLumaQzoneClient.fromLocalConfig(s"http://127.0.0.1:$port", "111", None)
        .toOption.getOrElse(fail("Expected valid local configuration"))
      assert(client.comment(sampleComment).attempt.unsafeRunSync().isLeft)
      assertEquals(calls.get(), 0)
    }
  }

  test("an approved comment sends the selected post and parent comment identifiers") {
    val calls = new AtomicInteger(0)
    withCommentServer("""{"retcode":0,"data":{"user_id":111}}""", calls) { port =>
      val client = SnowLumaQzoneClient.fromLocalConfig(s"http://127.0.0.1:$port", "111", None)
        .toOption.getOrElse(fail("Expected valid local configuration"))
      val remote = client.comment(sampleComment).unsafeRunSync()
      assertEquals(remote.map(_.value), Some("remote-3"))
      assertEquals(calls.get(), 1)
    }
  }

  private def withCommentServer(loginBody: String, commentCalls: AtomicInteger)(run: Int => Unit): Unit =
    val server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0)
    server.createContext("/get_login_info", exchange => respond(exchange, loginBody))
    server.createContext("/comment_qzone", exchange => {
      val body = new String(exchange.getRequestBody.readAllBytes(), StandardCharsets.UTF_8)
      assert(body.contains("\"tid\":\"post-1\""))
      assert(body.contains("\"target_uin\":111"))
      assert(body.contains("\"comment_id\":\"parent-2\""))
      assert(body.contains("\"comment_uin\":333"))
      commentCalls.incrementAndGet()
      respond(exchange, """{"retcode":0,"data":{"comment_id":"remote-3"}}""")
    })
    server.start()
    try run(server.getAddress.getPort)
    finally server.stop(0)

  private def withServer(
    loginBody: String,
    publishBody: String,
    publishCalls: AtomicInteger
  )(run: Int => Unit): Unit =
    val server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0)
    server.createContext("/get_login_info", exchange => respond(exchange, loginBody))
    server.createContext("/send_qzone_msg", exchange => {
      publishCalls.incrementAndGet()
      respond(exchange, publishBody)
    })
    server.start()
    try run(server.getAddress.getPort)
    finally server.stop(0)

  private def respond(exchange: HttpExchange, body: String): Unit =
    val bytes = body.getBytes(StandardCharsets.UTF_8)
    exchange.getResponseHeaders.add("Content-Type", "application/json")
    exchange.sendResponseHeaders(200, bytes.length)
    try exchange.getResponseBody.write(bytes)
    finally exchange.close()

  private def samplePost: QzonePostDraft =
    QzonePostDraft(
      QzonePostId.fromLong(1).toOption.getOrElse(fail("Expected ID")),
      UserId.fromLong(1).toOption.getOrElse(fail("Expected user ID")),
      QzonePostContent.fromString("测试草稿").toOption.getOrElse(fail("Expected content")),
      QzoneVisibility.Friends,
      Timestamp.fromInstant(Instant.now()),
      QzonePostStatus.Sending,
      None,
      None,
      Timestamp.fromInstant(Instant.now())
    )

  private def sampleComment: QzoneCommentDraft = QzoneCommentDraft(
    QzoneCommentDraftId.fromLong(1).toOption.getOrElse(fail("Expected comment draft ID")),
    UserId.fromLong(1).toOption.getOrElse(fail("Expected user ID")),
    QzoneCommentKind.OwnReply,
    OneBotUserId.fromLong(111).toOption.getOrElse(fail("Expected target QQ")),
    QzoneRemotePostId.fromString("post-1").toOption.getOrElse(fail("Expected post ID")),
    Some(QzoneRemoteCommentId.fromString("parent-2").toOption.getOrElse(fail("Expected parent ID"))),
    Some(OneBotUserId.fromLong(333).toOption.getOrElse(fail("Expected parent author"))),
    QzoneCommentContent.fromString("测试回复").toOption.getOrElse(fail("Expected content")),
    Timestamp.fromInstant(Instant.now()), QzoneCommentStatus.Sending,
    None, None, Timestamp.fromInstant(Instant.now())
  )
