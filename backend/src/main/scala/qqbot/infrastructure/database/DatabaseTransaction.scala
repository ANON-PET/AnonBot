package qqbot.infrastructure.database

import cats.effect.IO
import cats.syntax.all.*

import java.sql.Connection

object DatabaseTransaction:
  def run[Result](connection: Connection)(action: IO[Result]): IO[Result] =
    IO.blocking(connection.getAutoCommit).flatMap { originalAutoCommit =>
      if !originalAutoCommit then action
      else
        IO.blocking(connection.setAutoCommit(false)) *>
          action.attempt.flatMap {
            case Right(result) => IO.blocking(connection.commit()).as(result)
            case Left(error) =>
              IO.blocking(connection.rollback()).attempt *> IO.raiseError(error)
          }.guarantee(IO.blocking(connection.setAutoCommit(originalAutoCommit)))
    }
