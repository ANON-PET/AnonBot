package qqbot.microservices.accounts.admin

import cats.effect.{ExitCode, IO, IOApp}
import cats.syntax.all.*
import qqbot.infrastructure.config.ApplicationConfig
import qqbot.infrastructure.database.DatabasePool
import qqbot.microservices.accounts.objects.{UserPassword, Username}
import qqbot.microservices.accounts.tables.UserAccountTable.UserAccountTable
import qqbot.microservices.accounts.utils.PasswordHashing

import java.util.Arrays

object SetLegacyPasswordMain extends IOApp:
  override def run(arguments: List[String]): IO[ExitCode] =
    arguments match
      case rawUsername :: Nil =>
        setup(rawUsername).as(ExitCode.Success).handleErrorWith { error =>
          IO.println(s"Password setup failed: ${error.getMessage}")
            .as(ExitCode.Error)
        }
      case _ =>
        IO.println(
          "Usage: runMain qqbot.microservices.accounts.admin.SetLegacyPasswordMain <username>"
        ).as(ExitCode.Error)

  private def setup(rawUsername: String): IO[Unit] =
    for
      username <- IO.fromEither(
        Username.fromString(rawUsername).leftMap(new IllegalArgumentException(_))
      )
      password <- readConfirmedPassword
      config <- ApplicationConfig.load
      updated <- DatabasePool.resource(config.database).use { dataSource =>
        for
          passwordMaterial <- PasswordHashing.create(password)
          (passwordSalt, passwordHash) = passwordMaterial
          result <- DatabasePool.withConnection(dataSource) { connection =>
            UserAccountTable.setInitialPassword(
              connection,
              username,
              passwordSalt,
              passwordHash
            )
          }
        yield result
      }
      _ <-
        if updated then
          IO.println(s"Initial password configured for @${username.value}.")
        else
          IO.raiseError(
            new IllegalStateException(
              "Account was not found or already has a password"
            )
          )
    yield ()

  private def readConfirmedPassword: IO[UserPassword] =
    for
      first <- readHidden("New password: ")
      second <- readHidden("Confirm password: ")
      matches = Arrays.equals(first, second)
      rawPassword = String(first)
      _ <- IO.delay {
        Arrays.fill(first, '\u0000')
        Arrays.fill(second, '\u0000')
      }
      _ <-
        if matches then IO.unit
        else IO.raiseError(new IllegalArgumentException("Passwords do not match"))
      password <- IO.fromEither(
        UserPassword.fromString(rawPassword).leftMap(new IllegalArgumentException(_))
      )
    yield password

  private def readHidden(prompt: String): IO[Array[Char]] =
    IO.blocking {
      Option(System.console())
        .map(_.readPassword(prompt))
        .getOrElse(
          throw new IllegalStateException(
            "An interactive terminal is required to enter the password"
          )
        )
    }
