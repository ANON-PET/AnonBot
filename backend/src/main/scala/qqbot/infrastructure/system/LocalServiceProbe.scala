package qqbot.infrastructure.system

import cats.effect.IO
import java.net.{InetSocketAddress, Socket}
import scala.util.Try

object LocalServiceProbe:
  def hasListener(port: Int): IO[Boolean] = IO.blocking {
    val socket = new Socket()
    try Try(socket.connect(new InetSocketAddress("127.0.0.1", port), 350)).isSuccess
    finally socket.close()
  }
